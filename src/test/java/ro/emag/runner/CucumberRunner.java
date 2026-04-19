package ro.emag.runner;

import org.junit.platform.suite.api.*;

@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(
    key   = "cucumber.glue",
    value = "ro.emag.steps"
)
@ConfigurationParameter(
    key   = "cucumber.plugin",
    value = "pretty, html:build/reports/cucumber/report.html, json:build/reports/cucumber/report.json"
)
@ConfigurationParameter(
    key   = "cucumber.publish.quiet",
    value = "true"
)
public class CucumberRunner {

}
