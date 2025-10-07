import com.github.javafaker.Faker;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.testng.Assert.assertEquals;

public class ProductTest{


    //Example Test case

    Faker faker = new Faker();
    Helper helper = new Helper();

    @BeforeTest
    public void setUp(){
        RestAssured.baseURI = helper.BASE_URL;
    }


    //Get all product
    @Test(priority = 1)
    public void getAllProduct(){

        Response response = RestAssured
                .get("/api/v1/products");
        assertEquals(response.getStatusCode(), 200);
        response.then().body(matchesJsonSchemaInClasspath("schema/getAllProduct.json"));
    }

    //Create product
    @Test(priority = 2)
    public void createProduct(){
        //Berfungsi responsePOST array didalam object
        List<String> images = new ArrayList<>();
        images.add(faker.internet().image());

        //Response object
        Map<String, Object> requestBodyMap = new HashMap<>();
        requestBodyMap.put("title", faker.commerce().productName());
        requestBodyMap.put("price", faker.number().numberBetween(100, 200));
        requestBodyMap.put("description", faker.lorem().sentence());
        requestBodyMap.put("categoryId", faker.number().numberBetween(1, 5));
        requestBodyMap.put("images", images);

        Response response = RestAssured
                .with()
                .contentType("application/json")
                .body(requestBodyMap)
                .request("POST", "/api/v1/products/");
        assertEquals(response.getStatusCode(), 201);
        response.then().body(matchesJsonSchemaInClasspath("schema/getSingleProduct.json"));

        //taking id
        String gettingID = response.jsonPath().getString("id");
        helper.setMyId(gettingID);
    }

    //delete product
    @Test(priority = 3)
    public void deleteProduct(){
        Response response = RestAssured
                .with()
                .request("DELETE", "/api/v1/products/"+helper.getMyId());
        assertEquals(response.getStatusCode(), 200);
    }



}
