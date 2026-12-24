package org.jenkinsci.plugins.pollscm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hudson.model.FreeStyleProject;
import hudson.triggers.SCMTrigger;
import org.htmlunit.html.HtmlPage;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

@WithJenkins
class PollNowActionWebTest {
    @Test
    void pollFromJobMenu(JenkinsRule r) throws Exception {
        FreeStyleProject job = r.createFreeStyleProject();
        r.buildAndAssertSuccess(job);
        SCMTrigger trigger = new SCMTrigger("");
        job.addTrigger(trigger);
        trigger.start(job, true);
        trigger.getDescriptor().synchronousPolling = true;

        PollNowAction action = job.getAction(PollNowAction.class);
        String actionUrl = job.getUrl() + action.getUrlName();
        JenkinsRule.WebClient client = r.createWebClient();
        client.assertFails(actionUrl + "/polling", 405);
        HtmlPage confirmation = client.goTo(actionUrl);
        assertFalse(trigger.getLogFile().exists());

        HtmlPage result = r.submit(confirmation.getFormByName("poll"));
        assertTrue(trigger.getLogFile().exists());
        assertEquals(r.getURL() + job.getUrl(), result.getUrl().toString());
    }
}
