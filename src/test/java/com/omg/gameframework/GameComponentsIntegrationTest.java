package com.omg.gameframework;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.omg.network.GameClient;
import com.omg.network.GameServerIntegrationTest;
import com.omg.types.Result;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.List;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class GameComponentsIntegrationTest
{
  private GameServerIntegrationTest m_GameServerIntegrationTest;
  private GameFramework             m_GameFramework;
  private GameClient                m_GameClient;

  @BeforeAll
  public void setupFramework() throws InterruptedException
  {
    m_GameServerIntegrationTest = new GameServerIntegrationTest();
    m_GameServerIntegrationTest.setupServer();

    m_GameClient = new GameClient("localhost", m_GameServerIntegrationTest.getLocalPort());
    Result<Void> connectionResult = m_GameClient.connect();
    assertTrue(connectionResult.succeeded(), "Client should connect successfully.");

    m_GameFramework = new GameFramework(m_GameClient)
    {
      @Override
      public void initializeGame()
      {
        // Game-specific initialization logic.
      }
    };
  }

  @AfterAll
  public void tearDownFramework() throws InterruptedException
  {
    if (m_GameClient != null)
    {
      Result<Void> disconnectResult = m_GameClient.disconnect();
      assertTrue(disconnectResult.succeeded(), "Client should disconnect successfully.");
    }
    m_GameServerIntegrationTest.tearDownServer();
  }

  @BeforeEach
  public void clearAllGameComponents()
  {
    m_GameFramework.clearAllGameComponents();
  }

  @Test
  public void testAddAndRetrieveGameComponents()
  {
    AbstractGameComponent componentA = new ExampleGameComponentA(m_GameFramework);
    AbstractGameComponent componentB = new ExampleGameComponentB(m_GameFramework);

    // Add components to the framework.
    m_GameFramework.addGameComponent(componentA);
    m_GameFramework.addGameComponent(componentB);

    // Validate added components.
    assertTrue(m_GameFramework.hasGameComponent(ExampleGameComponentA.class), "ComponentA should exist.");
    assertTrue(m_GameFramework.hasGameComponent(ExampleGameComponentB.class), "ComponentB should exist.");

    // Retrieve single components.
    ExampleGameComponentA retrievedComponentA = m_GameFramework.getGameComponent(ExampleGameComponentA.class);
    ExampleGameComponentB retrievedComponentB = m_GameFramework.getGameComponent(ExampleGameComponentB.class);

    assertNotNull(retrievedComponentA, "Retrieved ComponentA should not be null.");
    assertNotNull(retrievedComponentB, "Retrieved ComponentB should not be null.");
  }

  @Test
  public void testRetrieveAllGameComponentsOfType()
  {
    AbstractGameComponent componentA = new ExampleGameComponentA(m_GameFramework);
    AbstractGameComponent componentC = new ExampleGameComponentC(m_GameFramework); // Another instance derived from ComponentA.

    m_GameFramework.addGameComponent(componentA);
    m_GameFramework.addGameComponent(componentC);

    // Retrieve all components of the specified type.
    List<ExampleGameComponentA> allComponents = m_GameFramework.getAllGameComponents(ExampleGameComponentA.class);

    assertEquals(2, allComponents.size(), "There should be two components of type ExampleGameComponentA.");
  }

  @Test
  public void testGameComponentConstraints()
  {
    AbstractGameComponent componentA = new ExampleGameComponentA(m_GameFramework);

    // Add a component.
    m_GameFramework.addGameComponent(componentA);

    // Attempt to add the same component should fail.
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
    {
      m_GameFramework.addGameComponent(componentA);
    });

    assertEquals(String.format("The game component (%s) is already added.", componentA.toString()), exception.getMessage());
  }
}

// Example game component classes
class ExampleGameComponentA extends AbstractGameComponent
{
  public ExampleGameComponentA(GameFramework gameFramework)
  {
    super(gameFramework);
  }
}

class ExampleGameComponentB extends AbstractGameComponent
{
  public ExampleGameComponentB(GameFramework gameFramework)
  {
    super(gameFramework);
  }
}

class ExampleGameComponentC extends ExampleGameComponentA
{
  public ExampleGameComponentC(GameFramework gameFramework)
  {
    super(gameFramework);
  }
}
