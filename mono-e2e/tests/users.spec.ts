import { test, expect } from "@playwright/test";

test.describe("ユーザー検索", () => {
  test("一覧表示・ページング・ソートができる", async ({ page }) => {
    await page.goto("/users", { waitUntil: "networkidle" });

    await expect(
      page.getByRole("heading", { name: "ユーザー検索画面" }),
    ).toBeVisible();

    const rows = page.locator("tbody tr");
    await expect(rows).toHaveCount(10);
    await expect(rows.first()).toContainText("1");
    await expect(rows.first()).toContainText("Alice");

    await page
      .getByRole("navigation")
      .getByRole("link", { name: "次へ" })
      .click();
    await expect(rows.first()).toContainText("11");
    await expect(rows.first()).toContainText("Kevin");

    await page.goto("/users", { waitUntil: "networkidle" });
    await page
      .locator("thead")
      .getByRole("link", { name: "ユーザーID" })
      .click();
    await expect(rows.first()).toContainText("20");
    await expect(rows.first()).toContainText("Tina");
  });

  test("条件を指定して検索できる", async ({ page }) => {
    await page.goto("/users", { waitUntil: "networkidle" });
    const rows = page.locator("tbody tr");

    await page.locator("#search-id").fill("");
    await page.locator("#search-name").fill("ali");
    await page.getByRole("button", { name: "検索" }).click();

    await expect(rows).toHaveCount(1);
    await expect(rows.first()).toContainText("1");
    await expect(rows.first()).toContainText("Alice");

    await page.locator("#search-name").fill("noexists");
    await page.getByRole("button", { name: "検索" }).click();
    await expect(page.locator("tbody")).toContainText(
      "該当するユーザーが見つかりませんでした",
    );
  });
});

test.describe("ユーザー登録・詳細取得・更新・削除", () => {
  test.afterEach(async ({ request }) => {
    await request.delete("http://localhost:8080/users/21");
  });

  test("ユーザーの新規登録・詳細表示・更新・削除ができる", async ({ page }) => {
    const dialogs: string[] = [];
    page.on("dialog", async (dialog) => {
      dialogs.push(dialog.message());
      await dialog.accept();
    });

    await page.goto("/users", { waitUntil: "networkidle" });
    await page.getByRole("link", { name: "新規登録" }).click();
    await expect(page).toHaveURL("/users/new");

    await page.locator("#user-id").fill("21");
    await page.locator("#user-name").fill("Uma");
    await page.getByRole("button", { name: "登録" }).click();

    await expect(page).toHaveURL("/users");
    expect(dialogs).toContain("登録しました");

    await page.locator("#search-id").fill("21");
    await page.getByRole("button", { name: "検索" }).click();
    await expect(page.locator("tbody")).toContainText("Uma");

    await page
      .locator("tbody")
      .getByRole("link", { name: "21", exact: true })
      .click();
    await expect(page).toHaveURL("/users/21");
    await expect(page.locator("span#user-id")).toContainText("21");
    await expect(page.locator("#user-name")).toHaveValue("Uma");

    await page.locator("#user-name").fill("Uma updated");
    await page.getByRole("button", { name: "更新" }).click();

    await expect.poll(() => dialogs).toContain("更新しました");

    await page.getByRole("link", { name: "戻る" }).click();
    await expect(page).toHaveURL("/users");
    await page.locator("#search-id").fill("21");
    await page.getByRole("button", { name: "検索" }).click();
    await expect(page.locator("tbody")).toContainText("Uma updated");

    await page
      .locator("tbody")
      .getByRole("link", { name: "21", exact: true })
      .click();
    await page.getByRole("button", { name: "削除" }).click();

    await expect(page).toHaveURL("/users");
    expect(dialogs).toContain("削除しました");

    await page.locator("#search-id").fill("21");
    await page.getByRole("button", { name: "検索" }).click();
    await expect(page.locator("tbody")).toContainText(
      "該当するユーザーが見つかりませんでした",
    );
  });
});
