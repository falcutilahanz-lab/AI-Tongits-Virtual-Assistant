package com.hanz.tongits;
import java.util.*;

/** Card = 0..51: rank c%13 (0 = Ace), suit c/13. Masks are bit sets of cards. */
public class Game {
  static final List<Long> MELDS = new ArrayList<>();
  static {
    for (int r = 0; r < 13; r++) {
      long all = 0; for (int s = 0; s < 4; s++) all |= 1L << (s * 13 + r);
      MELDS.add(all); for (int s = 0; s < 4; s++) MELDS.add(all & ~(1L << (s * 13 + r)));
    }
    for (int s = 0; s < 4; s++) for (int a = 0; a < 11; a++) for (int n = 3; a + n <= 13; n++)
      MELDS.add(((1L << n) - 1) << (s * 13 + a));
  }
  public static String name(int c) { return "A23456789TJQK".charAt(c % 13) + "" + "♣♦♥♠".charAt(c / 13); }
  static int value(int c) { return Math.min(c % 13 + 1, 10); }

  /** Lowest unmatched points for a hand, using non-overlapping sets and runs. */
  public static int deadwood(long hand) {
    if (hand == 0) return 0;
    long low = hand & -hand;
    int best = value(Long.numberOfTrailingZeros(low)) + deadwood(hand ^ low);
    for (long m : MELDS) if ((m & low) != 0 && (m & hand) == m) best = Math.min(best, deadwood(hand & ~m));
    return best;
  }

  public final long[] hands = new long[3]; // 0 = you
  public final List<Integer> deck = new ArrayList<>(), discards = new ArrayList<>();
  public boolean drawn = true; // dealer starts with 13
  public String result;

  public Game(Random rnd) {
    for (int c = 0; c < 52; c++) deck.add(c);
    Collections.shuffle(deck, rnd);
    for (int p = 0; p < 3; p++) for (int i = 0; i < (p == 0 ? 13 : 12); i++) hands[p] |= 1L << pop();
  }
  private int pop() { return deck.remove(deck.size() - 1); }

  public boolean canTake() {
    if (drawn || result != null || discards.isEmpty()) return false;
    int c = discards.get(discards.size() - 1);
    for (long m : MELDS) if ((m >>> c & 1) == 1 && (m & (hands[0] | 1L << c)) == m) return true;
    return false;
  }
  public void draw(boolean fromDiscard) {
    if (drawn || result != null || (fromDiscard && !canTake())) return;
    hands[0] |= 1L << (fromDiscard ? discards.remove(discards.size() - 1) : pop());
    drawn = true; check(0);
  }
  public void discard(int c) {
    if (!drawn || result != null || (hands[0] >>> c & 1) == 0) return;
    hands[0] ^= 1L << c; discards.add(c); drawn = false; check(0);
    for (int p = 1; p < 3 && result == null; p++) bot(p);
    if (result == null && deck.isEmpty()) {
      int w = 0; for (int p = 1; p < 3; p++) if (deadwood(hands[p]) < deadwood(hands[w])) w = p;
      result = "Stock is empty. " + who(w) + " with the lowest points.";
    }
  }
  private void bot(int p) {
    if (deck.isEmpty()) return;
    hands[p] |= 1L << pop(); check(p);
    if (result != null) return;
    int pick = -1, best = 999;
    for (int c = 0; c < 52; c++) if ((hands[p] >>> c & 1) == 1) {
      int d = deadwood(hands[p] & ~(1L << c)); if (d < best) { best = d; pick = c; }
    }
    hands[p] &= ~(1L << pick); discards.add(pick); check(p);
  }
  private void check(int p) { if (result == null && deadwood(hands[p]) == 0) result = "Tongits! " + who(p) + "."; }
  private static String who(int p) { return p == 0 ? "You win" : "Bot " + p + " wins"; }

  /** Unseen cards that would lower your deadwood or join a meld. Returns {helpful, unseen}. */
  public int[] outs() {
    long seen = hands[0]; for (int c : discards) seen |= 1L << c;
    int now = deadwood(hands[0]), good = 0, unseen = 0;
    for (int c = 0; c < 52; c++) if ((seen >>> c & 1) == 0) {
      unseen++; if (deadwood(hands[0] | 1L << c) < now + value(c)) good++;
    }
    return new int[]{good, unseen};
  }
}
