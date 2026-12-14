package com.placement.tests.listeners;

import org.testng.IReporter;
import org.testng.ISuite;
import org.testng.ISuiteResult;
import org.testng.ITestResult;
import org.testng.xml.XmlSuite;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Custom TestNG report (IReporter): writes test-output/custom-report.html in the CampusHire colours,
 * with pass/fail/skip totals, groups, duration, and the failure analysis + screenshot for failures.
 */
public class CustomReporter implements IReporter {

    @Override
    public void generateReport(List<XmlSuite> xmlSuites, List<ISuite> suites, String outputDirectory) {
        List<ITestResult> all = new ArrayList<>();
        for (ISuite suite : suites) {
            for (ISuiteResult sr : suite.getResults().values()) {
                all.addAll(sr.getTestContext().getPassedTests().getAllResults());
                all.addAll(sr.getTestContext().getFailedTests().getAllResults());
                all.addAll(sr.getTestContext().getSkippedTests().getAllResults());
            }
        }
        all.sort(Comparator.comparingLong(ITestResult::getStartMillis));
        long passed = all.stream().filter(r -> r.getStatus() == ITestResult.SUCCESS).count();
        long failed = all.stream().filter(r -> r.getStatus() == ITestResult.FAILURE).count();
        long skipped = all.size() - passed - failed;

        File file = new File("test-output/custom-report.html");
        file.getParentFile().mkdirs();
        try (PrintWriter out = new PrintWriter(file)) {
            out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>CampusHire test report</title><style>"
                    + "body{font-family:Arial,sans-serif;background:#f8f6f1;color:#161614;padding:32px}"
                    + "h1{font-weight:600}.kpi{display:inline-block;background:#fff;border:1px solid #e7e2d8;border-radius:12px;padding:12px 20px;margin-right:12px}"
                    + ".kpi b{display:block;font-size:26px}table{border-collapse:collapse;width:100%;background:#fff;margin-top:24px}"
                    + "th,td{text-align:left;padding:8px 12px;border-bottom:1px solid #f0ece5;font-size:14px}th{color:#5c5850;font-weight:500}"
                    + ".PASS{color:#1f7a4d;font-weight:600}.FAIL{color:#b3261e;font-weight:600}.SKIP{color:#8a5300;font-weight:600}"
                    + "</style></head><body>");
            out.printf("<h1>CampusHire UI test report</h1><p>Generated %s</p>%n", LocalDateTime.now().withNano(0));
            out.printf("<div class='kpi'>Total<b>%d</b></div><div class='kpi'>Passed<b class='PASS'>%d</b></div>"
                    + "<div class='kpi'>Failed<b class='FAIL'>%d</b></div><div class='kpi'>Skipped<b class='SKIP'>%d</b></div>%n",
                    all.size(), passed, failed, skipped);
            out.println("<table><tr><th>Class</th><th>Test</th><th>Groups</th><th>Status</th><th>Time (ms)</th><th>Failure analysis</th></tr>");
            for (ITestResult r : all) {
                String status = r.getStatus() == ITestResult.SUCCESS ? "PASS" : r.getStatus() == ITestResult.FAILURE ? "FAIL" : "SKIP";
                String analysis = r.getAttribute("failureCategory") == null ? ""
                        : r.getAttribute("failureCategory") + ": " + r.getAttribute("failureHint")
                          + (r.getAttribute("screenshot") == null ? "" : "<br><small>" + r.getAttribute("screenshot") + "</small>");
                out.printf("<tr><td>%s</td><td>%s</td><td>%s</td><td class='%s'>%s</td><td>%d</td><td>%s</td></tr>%n",
                        r.getTestClass().getRealClass().getSimpleName(), r.getMethod().getMethodName(),
                        String.join(", ", r.getMethod().getGroups()), status, status,
                        r.getEndMillis() - r.getStartMillis(), analysis);
            }
            out.println("</table></body></html>");
        } catch (IOException e) {
            System.err.println("Could not write custom report: " + e.getMessage());
        }
    }
}
