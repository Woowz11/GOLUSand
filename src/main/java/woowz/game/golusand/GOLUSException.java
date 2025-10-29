package woowz.game.golusand;

import woowz.lib.exception.WLException;

public class GOLUSException extends WLException {
    public GOLUSException(String Message) { super(Message); }
    public GOLUSException(String Message, Exception e) { super(Message, e); }
}
