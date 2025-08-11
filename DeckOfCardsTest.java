package com.games.automation.checkers_deckofcards_automation;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class DeckOfCardsTest {

    @Test
    public void testBlackjackGame() {
        // Base API URL for Deck of Cards
        RestAssured.baseURI = "https://deckofcardsapi.com/api/deck";

        // Step 1-2: Confirm site is up
        Response ping = RestAssured.get("https://deckofcardsapi.com/");
        Assert.assertEquals(ping.statusCode(), 200, "Site is not reachable.");
        System.out.println("✅ Site is reachable");

        // Step 3: Get a new deck
        Response newDeck = RestAssured.get("/new/");
        Assert.assertEquals(newDeck.statusCode(), 200, "Failed to create a new deck");
        String deckId = newDeck.jsonPath().getString("deck_id");
        Assert.assertNotNull(deckId, "Deck ID is null");
        System.out.println("✅ New deck created: " + deckId);

        // Step 4: Shuffle it
        Response shuffledDeck = RestAssured.get("/" + deckId + "/shuffle/");
        Assert.assertEquals(shuffledDeck.statusCode(), 200, "Shuffle request failed");
        Assert.assertTrue(shuffledDeck.jsonPath().getBoolean("shuffled"), "Deck was not shuffled");
        System.out.println("✅ Deck shuffled");

        // Step 5: Deal three cards to each of two players (6 total)
        Response drawCards = RestAssured.get("/" + deckId + "/draw/?count=6");
        Assert.assertEquals(drawCards.statusCode(), 200, "Failed to draw cards");

        List<String> allValues = drawCards.jsonPath().getList("cards.value");
        List<String> allSuits = drawCards.jsonPath().getList("cards.suit");

        Assert.assertEquals(allValues.size(), 6, "Did not draw exactly 6 cards");

        List<String> player1Values = allValues.subList(0, 3);
        List<String> player2Values = allValues.subList(3, 6);

        List<String> player1Suits = allSuits.subList(0, 3);
        List<String> player2Suits = allSuits.subList(3, 6);

        System.out.println("🎴 Player 1 cards: " + formatCards(player1Values, player1Suits));
        System.out.println("🎴 Player 2 cards: " + formatCards(player2Values, player2Suits));

        // Step 6-7: Check for blackjack (Ace + 10/JACK/QUEEN/KING)
        boolean p1HasBlackjack = hasBlackjack(player1Values);
        boolean p2HasBlackjack = hasBlackjack(player2Values);

        if (p1HasBlackjack || p2HasBlackjack) {
            if (p1HasBlackjack) {
                System.out.println("🏆 Player 1 has blackjack!");
            }
            if (p2HasBlackjack) {
                System.out.println("🏆 Player 2 has blackjack!");
            }
        } else {
            System.out.println("❌ No player has blackjack.");
        }
    }

    private boolean hasBlackjack(List<String> cards) {
        boolean hasAce = cards.contains("ACE");
        boolean hasTenValue = cards.stream().anyMatch(v ->
                v.equals("10") || v.equals("JACK") || v.equals("QUEEN") || v.equals("KING"));
        return hasAce && hasTenValue;
    }

    private String formatCards(List<String> values, List<String> suits) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.size(); i++) {
            sb.append(values.get(i)).append(" of ").append(suits.get(i));
            if (i < values.size() - 1) sb.append(", ");
        }
        return sb.toString();
    }
}
