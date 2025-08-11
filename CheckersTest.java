package com.games.automation.checkers_deckofcards_automation;

import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import org.testng.AssertJUnit;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class CheckersTest {

    WebDriver driver;
    WebDriverWait wait;

    @BeforeClass
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @Test
    public void playCheckersWithFiveMoves() throws InterruptedException {
        driver.get("https://www.gamesforthebrain.com/game/checkers/");

        // Wait for board
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("#board img")));
        AssertJUnit.assertTrue(driver.getTitle().toLowerCase().contains("checkers"));

        // Confirm site is ready
        waitForTurnMessage();

        // Make 5 legal moves
        makeMove("space62", "space53"); // 1st
        makeMove("space53", "space44"); // 2nd
        makeMove("space44", "space35"); // 3rd - capture
        makeMove("space64", "space53"); // 4th
        makeMove("space53", "space42"); // 5th

        // Restart
        driver.findElement(By.linkText("Restart...")).click();

        // Confirm restart success by allowing multiple valid messages
        wait.until(driver -> {
            String text = driver.findElement(By.id("message")).getText().toLowerCase();
            System.out.println("Post-restart message: " + text);
            return text.contains("make a move")
                    || text.contains("select an orange piece")
                    || text.contains("click on your orange piece");
        });
    }

    private void makeMove(String fromSpace, String toSpace) throws InterruptedException {
        waitForTurnMessage();
        getCell(fromSpace).click();
        Thread.sleep(500);
        getCell(toSpace).click();
        Thread.sleep(1500);
    }

    private WebElement getCell(String spaceName) {
        By locator = By.cssSelector("img[name='" + spaceName + "']");
        wait.until(ExpectedConditions.elementToBeClickable(locator));
        return driver.findElement(locator);
    }

    private void waitForTurnMessage() {
        wait.until(driver -> {
            String text = driver.findElement(By.id("message")).getText().toLowerCase();
            System.out.println("Current message: " + text);
            return text.contains("orange piece")
                    || text.contains("make a move")
                    || text.contains("click on your orange piece");
        });
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}

