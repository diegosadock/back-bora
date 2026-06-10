package com.studyrats.application.service;

import com.studyrats.interfaces.rest.dto.quality.CoverageBreakdownResponse;
import com.studyrats.interfaces.rest.dto.quality.QualityMetricsResponse;
import com.studyrats.interfaces.rest.dto.quality.SourceAnalysisResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
public class QualityMetricsService {

    private static final Pattern COVERAGE_BLOCK_PATTERN = Pattern.compile(
            "<span class=\"strong\">([0-9.]+)%\\s*</span>\\s*<span class=\"quiet\">(Statements|Branches|Functions|Lines)</span>",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern FRONTEND_TESTS_PATTERN = Pattern.compile("Tests\\s+(\\d+)\\s+passed\\s+\\((\\d+)\\)");
    private static final Pattern COMPLEXITY_PATTERN = Pattern.compile("\\b(if|for|while|case|catch|&&|\\|\\||\\?)\\b");
    private static final Pattern DEFECT_SIGNAL_PATTERN = Pattern.compile("\\b(TODO|FIXME|BUG|throw new RuntimeException|console\\.error)\\b", Pattern.CASE_INSENSITIVE);

    private final Path backendRoot;
    private final Path frontendRoot;

    @Autowired
    public QualityMetricsService(@Value("${quality.frontend.path:}") String configuredFrontendPath) {
        this(Path.of("").toAbsolutePath().normalize(), resolveFrontendRoot(Path.of("").toAbsolutePath().normalize(), configuredFrontendPath));
    }

    QualityMetricsService(Path backendRoot, Path frontendRoot) {
        this.backendRoot = backendRoot;
        this.frontendRoot = frontendRoot;
    }

    private static Path resolveFrontendRoot(Path backendRoot, String configuredFrontendPath) {
        if (configuredFrontendPath != null && !configuredFrontendPath.isBlank()) {
            return Path.of(configuredFrontendPath).toAbsolutePath().normalize();
        }

        return backendRoot.getParent().getParent().resolve("a3-front").normalize();
    }

    public QualityMetricsResponse readCurrentMetrics() {
        TestSummary backendTests = readSurefireReports();
        CoverageBreakdownResponse backendCoverage = readJacocoCoverage();
        CoverageBreakdownResponse frontendCoverage = readFrontendCoverage();
        CoverageBreakdownResponse coverage = averageCoverage(backendCoverage, frontendCoverage);
        double generalCoverage = round((coverage.statements() + coverage.branches() + coverage.functions() + coverage.lines()) / 4);
        int failedTests = backendTests.failures();
        int passedTests = Math.max(backendTests.total() - failedTests, 0);

        return buildResponse(
                generalCoverage,
                backendTests.total(),
                passedTests,
                failedTests,
                formatSeconds(backendTests.seconds()),
                failedTests,
                null,
                coverage,
                "Metricas lidas dos relatorios existentes em target e coverage."
        );
    }

    public QualityMetricsResponse runTestsAndCoverage() {
        CommandResult backend = runCommand(backendRoot, mavenCommand("test", "jacoco:report"), Duration.ofSeconds(180));
        CommandResult frontend = Files.exists(frontendRoot)
                ? runCommand(frontendRoot, npmCommand("run", "test:coverage"), Duration.ofSeconds(180))
                : new CommandResult(1, "Frontend nao encontrado em " + frontendRoot, Duration.ZERO);

        TestSummary backendTests = readSurefireReports();
        FrontendTestSummary frontendTests = parseFrontendTestSummary(frontend.output());
        CoverageBreakdownResponse backendCoverage = readJacocoCoverage();
        CoverageBreakdownResponse frontendCoverage = readFrontendCoverage();
        CoverageBreakdownResponse coverage = averageCoverage(backendCoverage, frontendCoverage);

        int totalTests = backendTests.total() + frontendTests.total();
        int failedTests = backendTests.failures() + frontendTests.failed();
        int passedTests = Math.max(totalTests - failedTests, 0);
        double generalCoverage = round((coverage.statements() + coverage.branches() + coverage.functions() + coverage.lines()) / 4);
        double seconds = backend.duration().toMillis() / 1000.0 + frontend.duration().toMillis() / 1000.0;
        String output = summarizeOutput(backend, frontend);

        return buildResponse(generalCoverage, totalTests, passedTests, failedTests, formatSeconds(seconds), failedTests, null, coverage, output);
    }

    public QualityMetricsResponse analyzeSource(MultipartFile file) {
        SourceAnalysisResponse analysis = analyzeUploadedFile(file);
        QualityMetricsResponse current = readCurrentMetrics();
        return buildResponse(
                current.coverage(),
                current.totalTests(),
                current.passedTests(),
                current.failedTests(),
                current.averageExecutionTime(),
                analysis.detectedDefectSignals(),
                analysis,
                current.coverageBreakdown(),
                "Analise estatica real concluida para " + analysis.fileName()
        );
    }

    private SourceAnalysisResponse analyzeUploadedFile(MultipartFile file) {
        String originalName = file.getOriginalFilename() == null ? "arquivo-sem-nome" : file.getOriginalFilename();
        try {
            List<String> sourceUnits = new ArrayList<>();
            if (originalName.toLowerCase(Locale.ROOT).endsWith(".zip")) {
                try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(file.getBytes()))) {
                    ZipEntry entry;
                    while ((entry = zip.getNextEntry()) != null) {
                        if (!entry.isDirectory() && isSourceFile(entry.getName())) {
                            sourceUnits.add(new String(zip.readAllBytes(), StandardCharsets.UTF_8));
                        }
                    }
                }
            } else if (isSourceFile(originalName)) {
                sourceUnits.add(new String(file.getBytes(), StandardCharsets.UTF_8));
            }

            int lines = sourceUnits.stream().mapToInt(this::countCodeLines).sum();
            int complexity = sourceUnits.stream().mapToInt(this::calculateCyclomaticComplexity).sum();
            int defects = sourceUnits.stream().mapToInt(this::countDefectSignals).sum();
            double averageComplexity = sourceUnits.isEmpty() ? 0 : round((double) complexity / sourceUnits.size());

            return new SourceAnalysisResponse(originalName, sourceUnits.size(), lines, averageComplexity, defects);
        } catch (IOException exception) {
            throw new IllegalArgumentException("Nao foi possivel analisar o arquivo enviado.", exception);
        }
    }

    private boolean isSourceFile(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.endsWith(".java") || lower.endsWith(".js") || lower.endsWith(".ts")
                || lower.endsWith(".tsx") || lower.endsWith(".jsx") || lower.endsWith(".json");
    }

    private int countCodeLines(String content) {
        return (int) content.lines()
                .map(String::trim)
                .filter(line -> !line.isBlank())
                .filter(line -> !line.startsWith("//"))
                .filter(line -> !line.startsWith("/*"))
                .filter(line -> !line.startsWith("*"))
                .count();
    }

    private int calculateCyclomaticComplexity(String content) {
        Matcher matcher = COMPLEXITY_PATTERN.matcher(content);
        int complexity = 1;
        while (matcher.find()) {
            complexity++;
        }
        return complexity;
    }

    private int countDefectSignals(String content) {
        Matcher matcher = DEFECT_SIGNAL_PATTERN.matcher(content);
        int count = 0;
        while (matcher.find()) {
            count++;
        }
        return count;
    }

    private TestSummary readSurefireReports() {
        Path reports = backendRoot.resolve("target").resolve("surefire-reports");
        if (!Files.exists(reports)) {
            return new TestSummary(0, 0, 0);
        }

        try (Stream<Path> files = Files.list(reports)) {
            return files
                    .filter(path -> path.getFileName().toString().startsWith("TEST-"))
                    .filter(path -> path.getFileName().toString().endsWith(".xml"))
                    .map(this::parseSurefireReport)
                    .reduce(new TestSummary(0, 0, 0), TestSummary::plus);
        } catch (Exception exception) {
            return new TestSummary(0, 0, 0);
        }
    }

    private TestSummary parseSurefireReport(Path report) {
        try {
            Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(report.toFile());
            Element suite = document.getDocumentElement();
            int tests = Integer.parseInt(suite.getAttribute("tests"));
            int failures = Integer.parseInt(suite.getAttribute("failures")) + Integer.parseInt(suite.getAttribute("errors"));
            double seconds = Double.parseDouble(suite.getAttribute("time"));
            return new TestSummary(tests, failures, seconds);
        } catch (Exception exception) {
            return new TestSummary(0, 0, 0);
        }
    }

    private CoverageBreakdownResponse readJacocoCoverage() {
        Path report = backendRoot.resolve("target").resolve("site").resolve("jacoco").resolve("jacoco.xml");
        if (!Files.exists(report)) {
            return new CoverageBreakdownResponse(0, 0, 0, 0);
        }

        try {
            Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(report.toFile());
            NodeList counters = document.getElementsByTagName("counter");
            double lines = 0;
            double branches = 0;
            double methods = 0;
            double instructions = 0;
            for (int index = 0; index < counters.getLength(); index++) {
                Element counter = (Element) counters.item(index);
                String type = counter.getAttribute("type");
                double value = percentage(counter);
                if ("LINE".equals(type)) lines = value;
                if ("BRANCH".equals(type)) branches = value;
                if ("METHOD".equals(type)) methods = value;
                if ("INSTRUCTION".equals(type)) instructions = value;
            }
            return new CoverageBreakdownResponse(instructions, branches, methods, lines);
        } catch (Exception exception) {
            return new CoverageBreakdownResponse(0, 0, 0, 0);
        }
    }

    private double percentage(Element counter) {
        double covered = Double.parseDouble(counter.getAttribute("covered"));
        double missed = Double.parseDouble(counter.getAttribute("missed"));
        double total = covered + missed;
        return total == 0 ? 0 : round((covered / total) * 100);
    }

    private CoverageBreakdownResponse readFrontendCoverage() {
        Path report = frontendRoot.resolve("coverage").resolve("index.html");
        if (!Files.exists(report)) {
            return new CoverageBreakdownResponse(0, 0, 0, 0);
        }

        try {
            String html = Files.readString(report, StandardCharsets.UTF_8);
            Matcher matcher = COVERAGE_BLOCK_PATTERN.matcher(html);
            double statements = 0;
            double branches = 0;
            double functions = 0;
            double lines = 0;
            while (matcher.find()) {
                double value = Double.parseDouble(matcher.group(1));
                String type = matcher.group(2).toLowerCase(Locale.ROOT);
                if ("statements".equals(type)) statements = value;
                if ("branches".equals(type)) branches = value;
                if ("functions".equals(type)) functions = value;
                if ("lines".equals(type)) lines = value;
            }
            return new CoverageBreakdownResponse(statements, branches, functions, lines);
        } catch (IOException exception) {
            return new CoverageBreakdownResponse(0, 0, 0, 0);
        }
    }

    private CoverageBreakdownResponse averageCoverage(CoverageBreakdownResponse backend, CoverageBreakdownResponse frontend) {
        if (isEmptyCoverage(backend)) {
            return frontend;
        }
        if (isEmptyCoverage(frontend)) {
            return backend;
        }
        return new CoverageBreakdownResponse(
                round((backend.statements() + frontend.statements()) / 2),
                round((backend.branches() + frontend.branches()) / 2),
                round((backend.functions() + frontend.functions()) / 2),
                round((backend.lines() + frontend.lines()) / 2)
        );
    }

    private boolean isEmptyCoverage(CoverageBreakdownResponse coverage) {
        return coverage.statements() == 0 && coverage.branches() == 0 && coverage.functions() == 0 && coverage.lines() == 0;
    }

    private QualityMetricsResponse buildResponse(double coverage, int totalTests, int passedTests, int failedTests,
                                                 String averageExecutionTime, int bugsFound, SourceAnalysisResponse sourceAnalysis,
                                                 CoverageBreakdownResponse coverageBreakdown, String output) {
        double defectRate = totalTests == 0 ? 0 : round(((double) bugsFound / totalTests) * 100);
        double complexity = sourceAnalysis == null ? calculateProjectComplexity() : sourceAnalysis.averageCyclomaticComplexity();
        String pipelineStatus = detectPipelineStatus(failedTests);
        return new QualityMetricsResponse(
                coverage,
                totalTests,
                passedTests,
                failedTests,
                averageExecutionTime,
                bugsFound,
                defectRate,
                complexity,
                pipelineStatus,
                coverage >= 80 && failedTests == 0 ? "Alta aderencia medida" : "Aderencia parcial medida",
                pipelineStatus.contains("configurado") ? "Processo padronizado e controlado" : "Processo em estruturacao",
                coverageBreakdown,
                sourceAnalysis,
                output
        );
    }

    private double calculateProjectComplexity() {
        Path sourceRoot = backendRoot.resolve("src").resolve("main").resolve("java");
        if (!Files.exists(sourceRoot)) {
            return 0;
        }

        try (Stream<Path> files = Files.walk(sourceRoot)) {
            List<Path> javaFiles = files.filter(path -> path.toString().endsWith(".java")).toList();
            if (javaFiles.isEmpty()) {
                return 0;
            }
            int total = 0;
            for (Path javaFile : javaFiles) {
                total += calculateCyclomaticComplexity(Files.readString(javaFile, StandardCharsets.UTF_8));
            }
            return round((double) total / javaFiles.size());
        } catch (IOException exception) {
            return 0;
        }
    }

    private String detectPipelineStatus(int failedTests) {
        boolean backendWorkflow = Files.exists(backendRoot.resolve(".github").resolve("workflows"));
        boolean frontendWorkflow = Files.exists(frontendRoot.resolve(".github").resolve("workflows"));
        if (!backendWorkflow && !frontendWorkflow) {
            return "CI/CD nao configurado";
        }
        return failedTests == 0 ? "CI/CD configurado e testes aprovados" : "CI/CD configurado com falhas de teste";
    }

    private String[] mavenCommand(String... goals) {
        String executable = System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win") ? "mvnw.cmd" : "./mvnw";
        String[] command = new String[goals.length + 1];
        command[0] = executable;
        System.arraycopy(goals, 0, command, 1, goals.length);
        return command;
    }

    private String[] npmCommand(String... args) {
        String executable = System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win") ? "npm.cmd" : "npm";
        String[] command = new String[args.length + 1];
        command[0] = executable;
        System.arraycopy(args, 0, command, 1, args.length);
        return command;
    }

    private CommandResult runCommand(Path directory, String[] command, Duration timeout) {
        Instant start = Instant.now();
        Path outputFile = null;
        try {
            outputFile = Files.createTempFile("bora-quality-", ".log");
            Process process = new ProcessBuilder(command)
                    .directory(directory.toFile())
                    .redirectErrorStream(true)
                    .redirectOutput(outputFile.toFile())
                    .start();
            boolean finished = process.waitFor(timeout.toMillis(), java.util.concurrent.TimeUnit.MILLISECONDS);
            if (!finished) {
                process.destroyForcibly();
                return new CommandResult(1, "Comando excedeu o tempo limite: " + String.join(" ", command), timeout);
            }
            String output = Files.readString(outputFile, StandardCharsets.UTF_8);
            return new CommandResult(process.exitValue(), output, Duration.between(start, Instant.now()));
        } catch (Exception exception) {
            return new CommandResult(1, exception.getMessage(), Duration.between(start, Instant.now()));
        } finally {
            if (outputFile != null) {
                try {
                    Files.deleteIfExists(outputFile);
                } catch (IOException ignored) {
                }
            }
        }
    }

    private FrontendTestSummary parseFrontendTestSummary(String output) {
        Matcher matcher = FRONTEND_TESTS_PATTERN.matcher(output);
        if (matcher.find()) {
            int passed = Integer.parseInt(matcher.group(1));
            int total = Integer.parseInt(matcher.group(2));
            return new FrontendTestSummary(total, Math.max(total - passed, 0));
        }
        return new FrontendTestSummary(0, 0);
    }

    private String summarizeOutput(CommandResult backend, CommandResult frontend) {
        return "Backend exit=" + backend.exitCode() + " (" + formatSeconds(backend.duration().toMillis() / 1000.0)
                + "); Frontend exit=" + frontend.exitCode() + " (" + formatSeconds(frontend.duration().toMillis() / 1000.0) + ").";
    }

    private String formatSeconds(double seconds) {
        return round(seconds) + "s";
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private record TestSummary(int total, int failures, double seconds) {
        TestSummary plus(TestSummary other) {
            return new TestSummary(total + other.total, failures + other.failures, seconds + other.seconds);
        }
    }

    private record FrontendTestSummary(int total, int failed) {
    }

    private record CommandResult(int exitCode, String output, Duration duration) {
    }
}
