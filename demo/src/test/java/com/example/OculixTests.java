package com.example;

import org.junit.jupiter.api.*;
import org.sikuli.script.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class OculixTests {

    private static final String CHROME_EXE = "C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe";
    private static final Path IMAGE_DIR = Paths.get(System.getProperty("user.dir"), "oculix-images");

    private static Screen screen;
    private static Process chrome;
    private static Path userDataDir;

    @BeforeAll
    static void setup() throws IOException {
        if (!Files.exists(IMAGE_DIR)) Files.createDirectories(IMAGE_DIR);
        ImagePath.add(IMAGE_DIR.toString());
        screen = new Screen();
        userDataDir = Files.createTempDirectory("oculix-chrome-test-");
    }

    @AfterEach
    void cleanup() throws Exception {
        String marker = userDataDir.getFileName().toString();
        String ps = "Get-CimInstance Win32_Process -Filter \"Name='chrome.exe'\" | "
                + "Where-Object { $_.CommandLine -like '*" + marker + "*' } | "
                + "ForEach-Object { Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue }";
        new ProcessBuilder("powershell.exe", "-NoProfile", "-Command", ps)
                .redirectErrorStream(true).start().waitFor();
        chrome = null;
        Thread.sleep(3000);
    }

    // Part 2

    @Test
    @Order(1)
    void wikipediaSearchShowsSeleniumSoftwareHeading() throws Exception {
        launchChrome("https://www.wikipedia.org/");

        screen.waitText("Wikipedia", 15);
        screen.type("Selenium (software)\n");

        Match heading = screen.waitText("Selenium (software)", 15);
        assertNotNull(heading);
    }

    @Test
    @Order(2)
    void googleSearchTitleReflectsQuery() throws Exception {
        launchChrome("https://www.google.com/search?q=Selenium+WebDriver");

        Match m = screen.waitText("Selenium WebDriver", 15);
        assertNotNull(m);
    }

    @Test
    @Order(3)
    void saucedemoCartAddTwoRemoveOne() throws Exception {
        launchChrome("https://www.saucedemo.com/");

        Match userInput = screen.waitText("Username", 15);
        userInput.click();
        Thread.sleep(300);
        screen.type("standard_user\tsecret_sauce\n");

        screen.waitText("Sauce Labs Backpack", 15);

        screen.findText("Add to cart").click();
        Thread.sleep(500);
        screen.findText("Add to cart").click();
        Thread.sleep(500);

        assertEquals(2, screen.findAllText("Remove").size());

        screen.findText("Remove").click();
        Thread.sleep(500);

        assertEquals(1, screen.findAllText("Remove").size());
    }

    @Test
    @Order(4)
    void udCisc108Fall2026HasOpenSeats() throws Exception {
        launchChrome("http://primus.nss.udel.edu/CoursesSearch/search-results"
                + "?term=2268&search_type=O&course_sec=CISC108"
                + "&subj_area_code=&session=&course_title=&loc=&campus=All"
                + "&instrtn_mode=All&credit=Any&text_info=All&college=");

        screen.waitText("CISC108", 15);

        String pageText = screen.text();
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)\\s*OF\\s*(\\d+)").matcher(pageText);
        boolean anyOpen = false;
        while (m.find()) {
            if (Integer.parseInt(m.group(1)) > 0) { anyOpen = true; break; }
        }
        assertTrue(anyOpen);
    }

    // Part 1

    @Test
    @Order(5)
    void cisc615SpringInstructorIsClauseJim() throws Exception {
        String user = System.getenv("UD_USERNAME");
        String pass = System.getenv("UD_PASSWORD");
        assumeTrue(user != null && !user.isBlank() && pass != null && !pass.isBlank(),
                "Set UD_USERNAME and UD_PASSWORD env vars to run this test");

        launchChrome("http://primus.nss.udel.edu/CoursesSearch/login.jsp");

        Match userField = screen.waitText("Username", 20);
        userField.click();
        Thread.sleep(300);
        screen.type(user + "\t" + pass);
        Thread.sleep(300);
        screen.findText("LOGIN").click();

        System.out.println(">>> Approve the authenticator push on your phone (up to 90s)...");
        screen.waitText("Course Search", 90);

        launchChromeReusingAuth("https://udapps.nss.udel.edu/CoursesSearch/search-results"
                + "?term=2263&search_type=&course_sec=CISC615"
                + "&subj_area_code=&session=&course_title=&loc=&campus=All"
                + "&instrtn_mode=All&credit=Any&text_info=All&college=");

        screen.waitText("CISC615", 30);

        String pageText = screen.text();
        String normalized = pageText.replaceAll("\\s+", "");
        assertTrue(normalized.contains("Clause,Jim") || normalized.contains("ClauseJim"),
                "Expected 'Clause,Jim' on page. OCR saw: " + pageText);
    }

    private static void launchChrome(String url) throws IOException, InterruptedException {
        chrome = new ProcessBuilder(CHROME_EXE,
                "--new-window", "--start-maximized",
                "--user-data-dir=" + userDataDir.toString(),
                url).start();
        Thread.sleep(4000);
    }

    private static void launchChromeReusingAuth(String url) throws IOException, InterruptedException {
        new ProcessBuilder(CHROME_EXE,
                "--new-window", "--start-maximized",
                "--user-data-dir=" + userDataDir.toString(),
                url).start();
        Thread.sleep(4000);
    }
}
