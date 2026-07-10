package game.gui.controller;

import game.engine.*;
import game.engine.cards.Card;
import game.engine.cells.*;
import game.engine.exceptions.*;
import game.engine.monsters.*;

import java.io.IOException;

/**
 * MVC Controller: bridges the View (GameView) and the Model (Game engine).
 * Holds the last action result so the View can display it.
 */
public class GameController {

    private Game game;

    // Last turn feedback fields (read by View after each action)
    private String lastMessage = "";
    private int lastDiceRoll = 0;
    private Card lastCardDrawn = null;
    private boolean lastShieldBlocked = false;
    private boolean turnSkipped = false;
    private boolean powerupUsed = false;
    private String lastError = "";
    private boolean landedOnOpponent = false;
    private int lastBumpEnergyStolen = 0;
    private int lastBumpKnockback = 0;

    public GameController(Role playerRole) throws IOException {
        this.game = new Game(playerRole);
    }

    // ─────────────────── ACTIONS ───────────────────

    /**
     * Attempt to use the current monster's powerup before rolling.
     * Stores result in lastMessage / lastError.
     */
    public boolean usePowerup() {
        clearFeedback();
        try {
            game.usePowerup();
            powerupUsed = true;
            lastMessage = game.getCurrent().getName() + " used their powerup!";
            return true;
        } catch (OutOfEnergyException e) {
            lastError = "Not enough energy to use powerup! (Need 500)";
            return false;
        }
    }

    /**
     * Play the current turn: roll dice + move + cell effect.
     * Returns the dice value rolled, or -1 if turn was skipped (frozen).
     */
    public int playTurn() {
        clearFeedback();
        Monster current = game.getCurrent();

        // Check frozen first
        if (current.isFrozen()) {
            turnSkipped = true;
            lastMessage = current.getName() + " is FROZEN! Turn skipped.";
            try {
                game.playTurn();
            } catch (InvalidMoveException ex) {
                lastError = ex.getMessage();
            }
            return -1;
        }

        try {
            // Capture position before move for feedback
            int posBefore = current.getPosition();
            int energyBefore = current.getEnergy();

            game.playTurn();
            lastDiceRoll = game.getLastRoll();

            // Detect if a card was drawn (landing on CardCell)
            // Check if monster is on a card cell index
            int finalPos = current.getPosition();
            for (int ci : Constants.CARD_CELL_INDICES) {
                if (ci == finalPos) {
                    // A card was drawn - we track it via cards list size change
                    // The card effect is already applied; we log it in the message
                    lastMessage += "  🃏 Card drawn!";
                    break;
                }
            }

            int posAfter = current.getPosition();
            int energyAfter = current.getEnergy();
            int energyDelta = energyAfter - energyBefore;

            lastMessage = current.getName() + " moved from " + posBefore + " → " + posAfter;
            if (energyDelta != 0) {
                lastMessage += (energyDelta > 0 ? "  ⚡ +" : "  ⚡ ") + energyDelta + " energy";
            }

            // Landing directly on the opponent now triggers a bump instead of being blocked
            landedOnOpponent = game.didLastMoveLandOnOpponent();
            if (landedOnOpponent) {
                lastBumpEnergyStolen = game.getLastBumpEnergyStolen();
                lastBumpKnockback = game.getLastBumpKnockback();
                Monster opponentMonster = (current == game.getPlayer()) ? game.getOpponent() : game.getPlayer();
                lastMessage += "  💥 Bumped into " + opponentMonster.getName() + "!";
                if (lastBumpEnergyStolen > 0) {
                    lastMessage += " Stole ⚡" + lastBumpEnergyStolen + " energy";
                }
                if (lastBumpKnockback > 0) {
                    lastMessage += " and knocked them back " + lastBumpKnockback + " spaces!";
                } else {
                    lastMessage += "!";
                }
            }
        } catch (InvalidMoveException e) {
            lastError = e.getMessage();
        }

        powerupUsed = false;
        return lastDiceRoll;
    }

    // ─────────────────── GETTERS ───────────────────

    public Game getGame()                   { return game; }
    public String getLastMessage()          { return lastMessage; }
    public String getLastError()            { return lastError; }
    public int getLastDiceRoll()            { return lastDiceRoll; }
    public Card getLastCardDrawn()          { return lastCardDrawn; }
    public boolean wasShieldBlocked()       { return lastShieldBlocked; }
    public boolean wasTurnSkipped()         { return turnSkipped; }
    public boolean wasPowerupUsed()         { return powerupUsed; }
    public boolean wasLandedOnOpponent()    { return landedOnOpponent; }
    public int getLastBumpEnergyStolen()    { return lastBumpEnergyStolen; }
    public int getLastBumpKnockback()       { return lastBumpKnockback; }

    public Monster getPlayer()    { return game.getPlayer(); }
    public Monster getOpponent()  { return game.getOpponent(); }
    public Monster getCurrent()   { return game.getCurrent(); }
    public Board getBoard()       { return game.getBoard(); }
    public Monster getWinner()    { return game.getWinner(); }

    // ─────────────────── HELPERS ───────────────────

    private void clearFeedback() {
        lastMessage = "";
        lastError = "";
        lastDiceRoll = 0;
        lastCardDrawn = null;
        lastShieldBlocked = false;
        turnSkipped = false;
        powerupUsed = false;
        landedOnOpponent = false;
        lastBumpEnergyStolen = 0;
        lastBumpKnockback = 0;
    }

    /** Friendly type name for a Monster subclass */
    public static String monsterTypeName(Monster m) {
        if (m instanceof Dasher)       return "Dasher";
        if (m instanceof Dynamo)       return "Dynamo";
        if (m instanceof MultiTasker)  return "MultiTasker";
        if (m instanceof Schemer)      return "Schemer";
        return "Unknown";
    }

    /** Friendly type description for a Monster */
    public static String monsterTypeDesc(Monster m) {
        if (m instanceof Dasher)      return "Moves x2. Powerup: Momentum Rush (x3 for 3 turns)";
        if (m instanceof Dynamo)      return "Gains double energy. Powerup: Freeze opponent";
        if (m instanceof MultiTasker) return "Gains +200 bonus. Powerup: Focus Mode (normal speed)";
        if (m instanceof Schemer)     return "Gains +10 bonus. Powerup: Chain Attack all enemies";
        return "";
    }

    /** Status effects as human-readable string */
    public static String statusEffects(Monster m) {
        StringBuilder sb = new StringBuilder();
        if (m.isFrozen())    sb.append("❄ FROZEN  ");
        if (m.isShielded())  sb.append("🛡 SHIELDED  ");
        if (m.isConfused())  sb.append("🌀 CONFUSED (" + m.getConfusionTurns() + " turns)  ");
        if (m instanceof Dasher) {
            int mt = ((Dasher) m).getMomentumTurns();
            if (mt > 0) sb.append("⚡ MOMENTUM (" + mt + " turns)  ");
        }
        if (m instanceof MultiTasker) {
            int ns = ((MultiTasker) m).getNormalSpeedTurns();
            if (ns > 0) sb.append("🎯 FOCUS (" + ns + " turns)  ");
        }
        return sb.toString().trim();
    }
}
