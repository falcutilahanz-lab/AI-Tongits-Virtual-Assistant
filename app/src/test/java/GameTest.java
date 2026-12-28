import com.hanz.tongits.Game;
import org.junit.Test;
import java.util.Random;
import static org.junit.Assert.*;
public class GameTest {
  @Test public void meldsAndDeal() {
    assertEquals(0, Game.deadwood(0b111L));                          // A-2-3 run
    assertEquals(0, Game.deadwood(1L | 1L << 13 | 1L << 26));        // three Aces
    assertEquals(3, Game.deadwood(0b11L));
    Game g = new Game(new Random(1));
    assertEquals(13, Long.bitCount(g.hands[0])); assertEquals(15, g.deck.size());
  }
}
