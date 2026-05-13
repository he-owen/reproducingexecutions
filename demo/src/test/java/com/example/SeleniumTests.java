package com.example;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SeleniumTests {

    private static final String CAS_LOGIN_URL = "http://primus.nss.udel.edu/CoursesSearch/login.jsp";
    private static final String UD_SEARCH_URL = "https://udapps.nss.udel.edu/CoursesSearch/";
    private static final String UD_PUBLIC_SEARCH_URL = "http://primus.nss.udel.edu/CoursesSearch/";
    private static final Duration AUTH_WAIT = Duration.ofSeconds(90);

    private static WebDriver driver;
    private static WebDriverWait wait;

    @BeforeAll
    static void setup() {
        ChromeOptions options = new ChromeOptions();
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        options.setExperimentalOption("prefs", prefs);
        options.addArguments("--disable-features=PasswordLeakDetection,AutofillServerCommunication");
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, AUTH_WAIT);
        driver.manage().window().maximize();
    }

    @AfterAll
    static void teardown() {
        if (driver != null) driver.quit();
    }

    @AfterEach
    void pause() throws InterruptedException {
        Thread.sleep(3000);
    }

    // Part 2

    @Test
    @Order(1)
    void wikipediaSearchShowsSeleniumSoftwareHeading() {
        driver.get("https://www.wikipedia.org/");
        WebElement search = driver.findElement(By.id("searchInput"));
        search.sendKeys("Selenium (software)");
        search.submit();

        WebElement heading = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.id("firstHeading")));
        assertEquals("Selenium (software)", heading.getText().trim());
    }

    @Test
    @Order(2)
    void googleSearchTitleReflectsQuery() {
        driver.get("https://www.google.com/search?q=Selenium+WebDriver");

        List<WebElement> consent = driver.findElements(By.xpath(
                "//button[contains(.,'Accept all') or contains(.,'I agree') or contains(.,'Reject all')]"));
        if (!consent.isEmpty()) consent.get(0).click();

        wait.until(ExpectedConditions.titleContains("Selenium WebDriver"));
        assertTrue(driver.getTitle().contains("Selenium WebDriver"),
                "Page title should contain the query: " + driver.getTitle());
    }

    @Test
    @Order(3)
    void saucedemoCartAddTwoRemoveOne() {
        driver.get("https://www.saucedemo.com/");
        driver.findElement(By.id("user-name")).sendKeys("standard_user");
        driver.findElement(By.id("password")).sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();

        wait.until(ExpectedConditions.urlContains("/inventory"));
        driver.findElement(By.id("add-to-cart-sauce-labs-backpack")).click();
        driver.findElement(By.id("add-to-cart-sauce-labs-bike-light")).click();

        driver.findElement(By.cssSelector("a.shopping_cart_link")).click();
        wait.until(ExpectedConditions.urlContains("/cart"));
        assertEquals(2, driver.findElements(By.className("cart_item")).size(),
                "Cart should contain 2 items after adding backpack + bike light");

        driver.findElement(By.id("remove-sauce-labs-backpack")).click();
        assertEquals(1, driver.findElements(By.className("cart_item")).size(),
                "Cart should contain 1 item after removing backpack");

        String remaining = driver.findElement(By.className("inventory_item_name")).getText().trim();
        assertEquals("Sauce Labs Bike Light", remaining);
    }

    @Test
    @Order(4)
    void udCisc108Fall2026HasOpenSeats() {
        driver.get(UD_PUBLIC_SEARCH_URL);
        new Select(driver.findElement(By.id("term"))).selectByValue("2268"); // 2026 Fall
        new Select(driver.findElement(By.id("search_type"))).selectByValue("O"); // open seats only
        WebElement courseInput = driver.findElement(By.id("course_number"));
        courseInput.clear();
        courseInput.sendKeys("CISC108");
        driver.findElement(By.cssSelector("#itwd-validate button[type='submit']")).click();
        wait.until(ExpectedConditions.urlContains("search-results"));

        List<WebElement> rows = driver.findElements(By.cssSelector("table tbody tr"));
        assertFalse(rows.isEmpty(),
                "Expected at least one CISC108 section with open seats in Fall 2026");

        for (WebElement r : rows) {
            String seatsText = r.findElement(By.cssSelector("td.openseats")).getText().trim();
            int seats = Integer.parseInt(seatsText.split("\\s+")[0]); // "54 OF 60" -> 54
            assertTrue(seats > 0,
                    "search_type=O should only return rows with open seats > 0, got " + seats);
        }
    }

    // Part 1

    @Test
    @Order(5)
    void cisc615SpringInstructorIsClauseJim() {
        login();
        driver.get(UD_SEARCH_URL);

        new Select(driver.findElement(By.id("term"))).selectByValue("2263");
        WebElement courseInput = driver.findElement(By.id("course_number"));
        courseInput.clear();
        courseInput.sendKeys("CISC615");
        driver.findElement(By.cssSelector("#itwd-validate button[type='submit']")).click();

        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("table tbody tr")));
        WebElement row = findCisc615Row();
        String instructor = readInstructor(row);

        assertEquals("Clause,Jim", instructor);
    }

    // helpers

    private static void login() {
        String user = System.getenv("UD_USERNAME");
        String pass = System.getenv("UD_PASSWORD");
        assumeTrue(user != null && !user.isBlank() && pass != null && !pass.isBlank(),
                "Set UD_USERNAME and UD_PASSWORD env vars to run this test");

        driver.get(CAS_LOGIN_URL);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("username")));
        driver.findElement(By.id("username")).sendKeys(user);
        driver.findElement(By.id("password")).sendKeys(pass);
        driver.findElement(By.cssSelector("button[type='submit'][name='submitButton']")).click();

        System.out.println(">>> Approve the authenticator push on your phone (up to 90s)...");
        wait.until(d -> !d.getCurrentUrl().contains("cas.nss.udel.edu"));
    }

    private WebElement findCisc615Row() {
        for (WebElement r : driver.findElements(By.cssSelector("table tbody tr"))) {
            String text = r.getText();
            if (text.contains("CISC615") || text.contains("CISC 615")) return r;
        }
        throw new AssertionError("No row found for CISC 615 in results");
    }

    private String readInstructor(WebElement row) {
        List<WebElement> cells = row.findElements(By.cssSelector("td.instructor"));
        if (!cells.isEmpty()) return cells.get(0).getText().trim();

        List<WebElement> headers = driver.findElements(By.cssSelector("table thead th"));
        int idx = -1;
        for (int i = 0; i < headers.size(); i++) {
            if (headers.get(i).getText().trim().equalsIgnoreCase("Instructor")) { idx = i; break; }
        }
        if (idx < 0) throw new AssertionError("No 'Instructor' column header found (still logged out?)");
        return row.findElements(By.tagName("td")).get(idx).getText().trim();
    }
}
