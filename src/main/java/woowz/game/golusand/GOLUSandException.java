package woowz.game.golusand;

import woowz.lib.exception.WLException;

public class GOLUSandException extends WLException {
    public GOLUSandException(String Message) { super(Message); }
    public GOLUSandException(String Message, Exception e) { super(Message, e); }
}
