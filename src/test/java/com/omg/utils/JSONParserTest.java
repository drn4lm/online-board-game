package com.omg.utils;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

public class JSONParserTest
{
  @Test
  public void testEmptyObject()
  {
    String     json   = "{}";
    JSONParser parser = new JSONParser(json);
    Object     result = parser.parse();

    assertTrue(result instanceof Map, "Result should be a Map for JSON objects.");

    Map<?, ?> obj = (Map<?, ?>) result;

    assertTrue(obj.isEmpty(), "The parsed object should be empty.");
  }

  @Test
  public void testEmptyArray()
  {
    String     json   = "[]";
    JSONParser parser = new JSONParser(json);
    Object     result = parser.parse();

    assertTrue(result instanceof List, "Result should be a List for JSON arrays.");

    List<?> list = (List<?>) result;

    assertTrue(list.isEmpty(), "The parsed array should be empty.");
  }

  @Test
  public void testSimpleObject()
  {
    String     json   = "{\"name\":\"Alice\",\"age\":25}";
    JSONParser parser = new JSONParser(json);
    Object     result = parser.parse();

    assertTrue(result instanceof Map, "Result should be a Map for JSON objects.");

    Map<?, ?> obj = (Map<?, ?>) result;

    assertEquals("Alice", obj.get("name"), "Name should be 'Alice'.");

    Object ageObj = obj.get("age");

    // The parser returns an Integer if possible
    assertTrue(ageObj instanceof Integer, "Age should be parsed as an Integer.");
    assertEquals(25, ageObj, "Age must equal 25.");
  }

  @Test
  public void testNestedObjectAndArray()
  {
    String     json   = "{ \"person\": { \"name\": \"Bob\", \"hobbies\": [\"reading\", \"coding\"] } }";
    JSONParser parser = new JSONParser(json);
    Object     result = parser.parse();

    assertTrue(result instanceof Map, "Result should be a Map.");

    Map<?, ?> root = (Map<?, ?>) result;

    assertTrue(root.containsKey("person"), "Root object must contain key 'person'.");

    Object personObj = root.get("person");

    assertTrue(personObj instanceof Map, "The value of 'person' should be a Map.");

    Map<?, ?> person = (Map<?, ?>) personObj;

    assertEquals("Bob", person.get("name"), "Person's name should be 'Bob'.");

    Object hobbiesObj = person.get("hobbies");

    assertTrue(hobbiesObj instanceof List, "Hobbies should be a List.");

    List<?> hobbies = (List<?>) hobbiesObj;

    assertEquals(2, hobbies.size(), "There should be 2 hobbies.");
    assertEquals("reading", hobbies.get(0));
    assertEquals("coding", hobbies.get(1));
  }

  @Test
  public void testBooleanAndNullValues()
  {
    String     json   = "{ \"active\": true, \"deleted\": false, \"comment\": null }";
    JSONParser parser = new JSONParser(json);
    Object     result = parser.parse();

    assertTrue(result instanceof Map, "Result should be a Map.");

    Map<?, ?> obj = (Map<?, ?>) result;

    assertEquals(Boolean.TRUE, obj.get("active"), "Value of 'active' should be true.");
    assertEquals(Boolean.FALSE, obj.get("deleted"), "Value of 'deleted' should be false.");
    assertNull(obj.get("comment"), "Value of 'comment' should be null.");
  }

  @Test
  public void testArrayWithMixedValues()
  {
    String     json   = "[\"apple\", 123, true, null, { \"key\": \"value\" }]";
    JSONParser parser = new JSONParser(json);
    Object     result = parser.parse();

    assertTrue(result instanceof List, "Result should be a List.");

    List<?> list = (List<?>) result;

    assertEquals("apple", list.get(0), "First element should be 'apple'.");

    Object numObj = list.get(1);

    assertTrue(numObj instanceof Integer, "Number should be an Integer.");
    assertEquals(123, numObj, "Second element should equal 123.");

    assertEquals(Boolean.TRUE, list.get(2), "Third element should be true.");
    assertNull(list.get(3), "Fourth element should be null.");

    Object obj = list.get(4);

    assertTrue(obj instanceof Map, "Fifth element should be a Map.");

    Map<?, ?> nestedObj = (Map<?, ?>) obj;

    assertEquals("value", nestedObj.get("key"), "Nested object key should map to 'value'.");
  }

  @Test
  public void testStringWithEscapes()
  {
    // The JSON string contains escaped quotes, newline, and a unicode exclamation
    // mark.
    String     json   = "\"Hello \\\"World\\\"\\nNew Line \\u0021\"";
    JSONParser parser = new JSONParser(json);
    Object     result = parser.parse();

    assertTrue(result instanceof String, "Result should be a String.");

    String expected = "Hello \"World\"\nNew Line !";

    assertEquals(expected, result, "Escaped string was not parsed correctly.");
  }

  @Test
  public void testNumberParsing()
  {
    // Test for integer
    String     jsonInt   = "42";
    JSONParser parserInt = new JSONParser(jsonInt);
    Object     resultInt = parserInt.parse();

    assertTrue(resultInt instanceof Integer, "Integer value expected.");
    assertEquals(42, resultInt, "Parsed integer does not match.");

    // Test for floating-point
    String     jsonFloat   = "3.1415";
    JSONParser parserFloat = new JSONParser(jsonFloat);
    Object     resultFloat = parserFloat.parse();

    assertTrue(resultFloat instanceof Double, "Double value expected.");
    assertEquals(3.1415, (Double) resultFloat, 0.00001, "Parsed double does not match.");

    // Test for exponent notation
    String     jsonExp   = "-2.5e2";               // equals -250.0
    JSONParser parserExp = new JSONParser(jsonExp);
    Object     resultExp = parserExp.parse();

    assertTrue(resultExp instanceof Double, "Double value expected for exponent numbers.");
    assertEquals(-250.0, (Double) resultExp, 0.0001, "Parsed exponent number does not match.");
  }

  @Test
  public void testInvalidJsonThrowsException()
  {
    String     json      = "{ invalid json }";
    JSONParser parser    = new JSONParser(json);
    Exception  exception = assertThrows(RuntimeException.class, parser::parse, "Parser should throw RuntimeException for invalid JSON.");

    assertTrue(exception.getMessage().contains("Expected '\"' at position"), "Exception message should mention an unexpected character.");
  }

  @Test
  public void testExtraCharactersAfterJSONThrowsException()
  {
    String     json      = "{\"key\": \"value\"} extra";
    JSONParser parser    = new JSONParser(json);
    Exception  exception = assertThrows(RuntimeException.class, parser::parse, "Parser should throw RuntimeException when extra characters exist after a valid JSON value.");

    assertTrue(exception.getMessage().contains("Extra characters after the end of JSON input"), "Exception should mention extra characters after JSON input.");
  }
}
