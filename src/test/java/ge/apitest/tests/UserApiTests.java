package ge.apitest.tests;

import ge.apitest.model.User;
import ge.apitest.utils.DataBaseHelper;
import ge.apitest.utils.WireMockSetup;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.util.List;

import static io.restassured.RestAssured.given;

public class UserApiTests {
    private ObjectMapper objectMapper;

    @BeforeSuite
    public void setupSuite() {
        // Initialize database
        DataBaseHelper.initDatabase();

        // Start WireMock server
        WireMockSetup.setupStubsForDockerWireMock();

        // Configure RestAssured
        RestAssured.baseURI = WireMockSetup.BASE_URL;

        // Initialize ObjectMapper for JSON deserialization
        objectMapper = new ObjectMapper();

        System.out.println("Test suite setup completed");
    }

    @AfterSuite
    public void tearDownSuite() {
        // Close database connection
        DataBaseHelper.closeConnection();

        System.out.println("Test suite teardown completed");
    }

    @AfterMethod
    public void afterMethod(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String status = result.isSuccess() ? "PASSED" : "FAILED";
        DataBaseHelper.saveTestResult(testName, status);
    }

    @DataProvider(name = "getAllUsersData")
    public Object[][] getAllUsersData() {
        return new Object[][] {
                { 200, 3 } // Expected status code and number of users
        };
    }

    @Test(dataProvider = "getAllUsersData", description = "Test getting all users - positive scenario")
    public void testGetAllUsers_Positive(int expectedStatus, int expectedUserCount) throws Exception {
        Response response = given()
                .when()
                .get("/users")
                .then()
                .extract().response();

        // Verify status code
        Assert.assertEquals(response.getStatusCode(), expectedStatus,
                "Status code should be " + expectedStatus);

        // Deserialize response to List of Users
        List<User> users = objectMapper.readValue(
                response.getBody().asString(),
                new TypeReference<>() {
                }
        );

        // Verify user count
        Assert.assertEquals(users.size(), expectedUserCount,
                "Should return " + expectedUserCount + " users");

        // Verify user data structure
        Assert.assertNotNull(users.getFirst().getName(), "User should have a name");
        Assert.assertTrue(users.getFirst().getAge() > 0, "User should have a valid age");
        Assert.assertNotNull(users.getFirst().getGender(), "User should have a gender");

        System.out.println("Retrieved " + users.size() + " users successfully");
    }

    @DataProvider(name = "filterByAgeData")
    public Object[][] filterByAgeData() {
        return new Object[][] {
                { 30, 200, "Alice" },
                { 25, 200, "Bob" },
                { 66, 200, "George" }

        };
    }

    @Test(dataProvider = "filterByAgeData", description = "Test filtering users by age - positive scenario")
    public void testFilterByAge_Positive(int age, int expectedStatus, String expectedName) throws Exception {
        Response response = given()
                .queryParam("age", age)
                .when()
                .get("/users")
                .then()
                .extract().response();

        // Verify status code
        Assert.assertEquals(response.getStatusCode(), expectedStatus,
                "Status code should be " + expectedStatus);

        // Deserialize response
        List<User> users = objectMapper.readValue(
                response.getBody().asString(),
                new TypeReference<>() {
                }
        );

        // Verify filtered results
        Assert.assertFalse(users.isEmpty(), "Should return at least one user");
        Assert.assertEquals(users.getFirst().getAge(), age,
                "User age should match filter: " + age);
        Assert.assertEquals(users.getFirst().getName(), expectedName,
                "User name should be " + expectedName);

        System.out.println("Filtered by age " + age + ": found " + users.size() + " user(s)");
    }

    @DataProvider(name = "filterByGenderData")
    public Object[][] filterByGenderData() {
        return new Object[][] {
                { "male", 200, "Bob" },
                { "female", 200, "Alice" }

        };
    }

    @Test(dataProvider = "filterByGenderData", description = "Test filtering users by gender - positive scenario")
    public void testFilterByGender_Positive(String gender, int expectedStatus, String expectedName) throws Exception {
        Response response = given()
                .queryParam("gender", gender)
                .when()
                .get("/users")
                .then()
                .extract().response();

        // Verify status code
        Assert.assertEquals(response.getStatusCode(), expectedStatus,
                "Status code should be " + expectedStatus);

        // Deserialize response
        List<User> users = objectMapper.readValue(
                response.getBody().asString(),
                new TypeReference<>() {
                }
        );

        // Verify filtered results
        Assert.assertFalse(users.isEmpty(), "Should return at least one user");
        Assert.assertEquals(users.getFirst().getGender(), gender,
                "User gender should match filter: " + gender);
        Assert.assertEquals(users.getFirst().getName(), expectedName,
                "User name should be " + expectedName);

        System.out.println("Filtered by gender " + gender + ": found " + users.size() + " user(s)");
    }

    @DataProvider(name = "invalidAgeData")
    public Object[][] invalidAgeData() {
        return new Object[][] {
                { -1, 400 },
                { 0, 400 },
                { 50, 404 }
        };
    }

    @Test(dataProvider = "invalidAgeData", description = "Test invalid age parameter - negative scenario")
    public void testInvalidAge_Negative(int invalidAge, int expectedStatus) {
        Response response = given()
                .queryParam("age", invalidAge)
                .when()
                .get("/users")
                .then()
                .extract().response();

        // Verify status code
        Assert.assertEquals(response.getStatusCode(), expectedStatus,
                "Status code should be " + expectedStatus + " for invalid age");

        System.out.println("Invalid age test passed: returned status " + expectedStatus);
    }

    @DataProvider(name = "serverErrorData")
    public Object[][] serverErrorData() {
        return new Object[][] {
                { 500 }
        };
    }

    @Test(dataProvider = "serverErrorData", description = "Test internal server error - negative scenario")
    public void testInternalServerError_Negative(int expectedStatus) {
        WireMockSetup.setUpErroneousGetUsersStub();

        Response response = given()
                .when()
                .get("/users")
                .then()
                .extract().response();

        // Verify status code
        Assert.assertEquals(response.getStatusCode(), expectedStatus,
                "Status code should be " + expectedStatus);

        System.out.println("Server error test passed: returned status " + expectedStatus);

        WireMockSetup.restoreGetUsersStub();
    }

    @DataProvider(name = "invalidGenderData")
    public Object[][] invalidGenderData() {
        return new Object[][] {
                { "unknown", 422 }
        };
    }

    @Test(dataProvider = "invalidGenderData", description = "Test invalid gender parameter - negative scenario")
    public void testInvalidGender_Negative(String invalidGender, int expectedStatus) throws Exception {
        Response response = given()
                .queryParam("gender", invalidGender)
                .when()
                .get("/users")
                .then()
                .extract().response();

        // Verify status code
        Assert.assertEquals(response.getStatusCode(), expectedStatus,
                "Status code should be " + expectedStatus + " for invalid gender");

        // Verify empty list or proper error response
        List<User> users = objectMapper.readValue(
                response.getBody().asString(),
                new TypeReference<>() {
                }
        );

        Assert.assertEquals(users.size(), 0,
                "Should return empty list for invalid gender");

        System.out.println("Invalid gender test passed: returned empty list with status " + expectedStatus);
    }
}