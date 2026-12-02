package com.edu.selenium.pages;

import java.net.URI;
import java.util.List;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class CategoryPage extends BasePage {

  // ==============================
  // LOCATORS
  // ==============================

  private final By nameInput = By.name("name");
  private final By hiddenId = By.name("id");

  private final By categoryForm = By.cssSelector(
      "section form[action^='/admin/category/save']");

  private final By saveButton = By.cssSelector(
      "section form[action^='/admin/category/save'] "
          + "button[type='submit']");

  private final By resetButton = By.linkText("Làm mới");

  private final By categoryTable = By.cssSelector("section table");

  private final By categoryRows = By.cssSelector("section table tbody tr");

  private final By successMessage = By.cssSelector("section .alert-success");

  private final By errorMessage = By.cssSelector("section .alert-danger");

  public CategoryPage(WebDriver driver) {
    super(driver);
  }

  // ==============================
  // NAVIGATION
  // ==============================

  public String getNameMaxLength() {

    return find(nameInput)
        .getDomAttribute("maxlength");
  }

  public String getVisibleErrorMessage() {

    return driver.findElements(errorMessage)
        .stream()
        .filter(WebElement::isDisplayed)
        .map(WebElement::getText)
        .findFirst()
        .orElse("");
  }

  public String getVisibleSuccessMessage() {

    return driver.findElements(successMessage)
        .stream()
        .filter(WebElement::isDisplayed)
        .map(WebElement::getText)
        .findFirst()
        .orElse("");
  }

  public boolean hasManagementActions() {

    return find(saveButton).isEnabled()

        && driver.findElements(categoryRows)
            .stream()
            .allMatch(row ->

            row.findElement(By.linkText("Sửa"))
                .isDisplayed()

                && row.findElement(By.linkText("Xóa"))
                    .isDisplayed());
  }

  public void open() {
    openUrl("/admin/category");
  }

  public void refresh() {
    driver.navigate().refresh();
  }

  public String getCurrentPath() {

    return URI.create(getCurrentUrl())
        .getPath()
        .replaceAll(";jsessionid=[^/;]*", "");
  }

  public String getCurrentQuery() {

    return URI.create(getCurrentUrl()).getQuery();
  }

  // ==============================
  // CREATE / UPDATE
  // ==============================

  public void enterName(String name) {
    type(nameInput, name);
  }

  public void save() {

    // Lấy Form trước khi submit
    WebElement oldForm = find(categoryForm);

    // Kiểm tra HTML Validation hiện tại
    boolean blockedByClient = !getNameValidationMessage().isBlank();

    click(saveButton);

    if (!blockedByClient) {

      // Chờ Form cũ không còn thuộc DOM
      wait.until(
          ExpectedConditions.stalenessOf(oldForm));
    }
  }

  public void createCategory(String name) {

    reset();
    enterName(name);
    save();
  }

  public void reset() {
    click(resetButton);
  }

  // ==============================
  // READ
  // ==============================

  public record CategoryRow(int id, String name) {
  }

  public List<CategoryRow> getCategories() {

    find(categoryTable);

    return driver.findElements(categoryRows)
        .stream()
        .map(row -> new CategoryRow(

            Integer.parseInt(
                row.findElement(
                    By.cssSelector("td:nth-child(1)")).getText().trim()),

            row.findElement(
                By.cssSelector("td:nth-child(2)")).getDomProperty("textContent")))
        .toList();
  }

  public int getCategoryCount() {
    return getCategories().size();
  }

  public long countByName(String name) {

    return getCategories().stream()
        .filter(category -> category.name().equals(name))
        .count();
  }

  public boolean existsByName(String name) {
    return countByName(name) > 0;
  }

  public boolean existsById(int id) {

    return getCategories().stream()
        .anyMatch(category -> category.id() == id);
  }

  // ==============================
  // DYNAMIC XPATH
  // ==============================

  private String rowXPath(int id) {

    return "//section//table/tbody/tr"
        + "[td[1][normalize-space(.)='" + id + "']]";
  }

  public void editCategory(int id) {

    By editButton = By.xpath(
        rowXPath(id)
            + "//a[normalize-space(.)='Sửa']");

    click(editButton);
  }

  // ==============================
  // DELETE
  // ==============================

  public void requestDelete(int id) {

    By deleteButton = By.xpath(
        rowXPath(id)
            + "//a[normalize-space(.)='Xóa']");

    click(deleteButton);
  }

  public Alert waitForDeleteAlert() {

    return wait.until(
        ExpectedConditions.alertIsPresent());
  }

  public void confirmDelete() {
    waitForDeleteAlert().accept();
  }

  public void cancelDelete() {
    waitForDeleteAlert().dismiss();
  }

  public void deleteCategory(int id) {

    requestDelete(id);
    confirmDelete();
  }

  // ==============================
  // FORM STATE
  // ==============================

  public String getNameValue() {

    return find(nameInput)
        .getDomProperty("value");
  }

  public String getIdValue() {

    return wait.until(
        ExpectedConditions.presenceOfElementLocated(
            hiddenId))
        .getDomProperty("value");
  }

  public boolean isCreateMode() {

    String id = getIdValue();

    return id == null || id.isBlank();
  }

  // ==============================
  // VALIDATION / MESSAGE
  // ==============================

  public String getNameValidationMessage() {

    return find(nameInput)
        .getDomProperty("validationMessage");
  }

  public String getSuccessMessage() {
    return getText(successMessage);
  }

  public String getErrorMessage() {
    return getText(errorMessage);
  }

  public boolean isCategoryPageDisplayed() {

    try {

      wait.until(
          ExpectedConditions.visibilityOfElementLocated(
              categoryForm));

      return true;

    } catch (TimeoutException e) {

      return false;
    }
  }

  private void clickInView(By locator) {

    WebElement element = find(locator);

    JavascriptExecutor js = (JavascriptExecutor) driver;

    js.executeScript(
        "arguments[0].scrollIntoView(" +
            "{block: 'center', inline: 'center'});",
        element);

    // Vẫn sử dụng Selenium click thông thường
    click(locator);
  }
}