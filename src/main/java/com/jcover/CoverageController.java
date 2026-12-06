package com.jcover;

import com.jcover.sample.Calculator;
import com.jcover.sample.GradeUtils;
import com.jcover.sample.StringUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * CoverageController
 * REST API for J-Cover.
 * GET  /api/coverage/calculator  - one class, as a JSON object
 * GET  /api/coverage/stringutils - one class, as a JSON object
 * GET  /api/coverage/gradeutils  - one class, as a JSON object
 * GET  /api/coverage             - all classes, as a JSON list
 * POST /api/coverage/analyze     - pasted code, as a JSON object
 */
@RestController
@CrossOrigin(origins = "http://localhost:5173")
public class CoverageController {

    private Map<String, Object> toResponse(CoverageData data) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("className", data.getClassName());
        result.put("totalLines", data.getTotalLines());
        result.put("coveredLines", data.getCoveredLines());
        result.put("missedLines", data.getMissedLines());
        result.put("coveragePercentage", data.getCoveragePercentage());
        result.put("missedLineNumbers", data.getMissedLineNumbers());
        result.put("coveredLineNumbers", data.getCoveredLineNumbers());
        result.put("totalBranches", data.getTotalBranches());
        result.put("coveredBranches", data.getCoveredBranches());
        result.put("missedBranches", data.getMissedBranches());
        result.put("branchCoveragePercentage", data.getBranchCoveragePercentage());
        result.put("partiallyCoveredLineNumbers", data.getPartiallyCoveredLineNumbers());
        result.put("testTotal", data.getTestTotal());
        result.put("testPassed", data.getTestPassed());
        result.put("testFailed", data.getTestFailed());
        result.put("testFailures", data.getTestFailures());
        result.put("fullyCoveredBranchLineNumbers", data.getFullyCoveredBranchLineNumbers());
        result.put("missedBranchLineNumbers", data.getMissedBranchLineNumbers());
        return result;
    }

    private Map<String, Object> runCalculatorCoverage() throws Exception {
        CoverageEngine engine = new CoverageEngine();
        CoverageData data = engine.analyze(Calculator.class);
        Object calc = engine.loadInstrumented(Calculator.class);
        Class<?> calcClass = calc.getClass();
        Method add = calcClass.getMethod("add", int.class, int.class);
        add.invoke(calc, 2, 3);
        Method subtract = calcClass.getMethod("subtract", int.class, int.class);
        subtract.invoke(calc, 5, 3);
        Method check = calcClass.getMethod("checkPositive", int.class);
        check.invoke(calc, 5);
        check.invoke(calc, -5);
        data = engine.finish(Calculator.class);
        return toResponse(data);
    }

    private Map<String, Object> runStringUtilsCoverage() throws Exception {
        CoverageEngine engine = new CoverageEngine();
        CoverageData data = engine.analyze(StringUtils.class);
        Object utils = engine.loadInstrumented(StringUtils.class);
        Class<?> utilsClass = utils.getClass();
        Method reverse = utilsClass.getMethod("reverse", String.class);
        reverse.invoke(utils, "abc");
        Method isEmpty = utilsClass.getMethod("isEmpty", String.class);
        isEmpty.invoke(utils, (String) null);
        isEmpty.invoke(utils, "");
        isEmpty.invoke(utils, "hello");
        Method capitalize = utilsClass.getMethod("capitalize", String.class);
        capitalize.invoke(utils, (String) null);
        capitalize.invoke(utils, "");
        capitalize.invoke(utils, "hello");
        data = engine.finish(StringUtils.class);
        return toResponse(data);
    }

    private Map<String, Object> runGradeUtilsCoverage() throws Exception {
        CoverageEngine engine = new CoverageEngine();
        CoverageData data = engine.analyze(GradeUtils.class);
        Object grade = engine.loadInstrumented(GradeUtils.class);
        Class<?> gradeClass = grade.getClass();
        Method getGrade = gradeClass.getMethod("getGrade", int.class);
        getGrade.invoke(grade, 95);
        getGrade.invoke(grade, 85);
        getGrade.invoke(grade, 75);
        getGrade.invoke(grade, 40);
        Method isPassing = gradeClass.getMethod("isPassing", int.class);
        isPassing.invoke(grade, 60);
        isPassing.invoke(grade, 40);
        data = engine.finish(GradeUtils.class);
        return toResponse(data);
    }

    private Map<String, Object> runEvalCoverage() throws Exception {
        Path mainDir = Path.of("src/main/java/com/jcover/eval");
        Path testDir = Path.of("src/test/java/com/jcover/eval");
        String[] names = {"BankAccount.java", "ShoppingCart.java", "Library.java", "BankDemo.java"};
        String[] testNames = {"BankAccountTest.java", "ShoppingCartTest.java", "LibraryTest.java", "BankDemoTest.java"};
        StringBuilder source = new StringBuilder();
        for (String name : names) {
            source.append("// FILE: ").append(name).append("\n");
            source.append(Files.readString(mainDir.resolve(name), StandardCharsets.UTF_8)).append("\n");
        }
        for (String name : testNames) {
            source.append("// FILE: ").append(name).append("\n");
            source.append(Files.readString(testDir.resolve(name), StandardCharsets.UTF_8)).append("\n");
        }
        PasteCodeService service = new PasteCodeService();
        CoverageData data = service.analyze("BankDemo", source.toString());
        Map<String, Object> result = toResponse(data);
        result.put("className", "Eval (4 classes)");
        return result;
    }

    @GetMapping("/api/coverage/calculator")
    public Map<String, Object> getCalculatorCoverage() throws Exception {
        return runCalculatorCoverage();
    }

    @GetMapping("/api/coverage/stringutils")
    public Map<String, Object> getStringUtilsCoverage() throws Exception {
        return runStringUtilsCoverage();
    }

    @GetMapping("/api/coverage/gradeutils")
    public Map<String, Object> getGradeUtilsCoverage() throws Exception {
        return runGradeUtilsCoverage();
    }

    @GetMapping("/api/coverage")
    public List<Map<String, Object>> getAllCoverage() throws Exception {
        return List.of(runCalculatorCoverage(), runStringUtilsCoverage(), runGradeUtilsCoverage(), runEvalCoverage());
    }

    @PostMapping("/api/coverage/analyze")
    public Map<String, Object> analyzePastedCode(@RequestBody Map<String, String> request) throws Exception {
        String className = request.get("className");
        String sourceCode = request.get("sourceCode");
        PasteCodeService service = new PasteCodeService();
        CoverageData data = service.analyze(className, sourceCode);
        return toResponse(data);
    }
}