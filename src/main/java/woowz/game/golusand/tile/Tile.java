package woowz.game.golusand.tile;

import woowz.game.golusand.tile.info.TFlow;
import woowz.game.golusand.tile.info.THard;

public class Tile {
    /** Твёрдое, не попускающее жидкость и газ (металл, камень) |ИЛИ| Сыпучее, пропускающее жидкость и газ (земля, песок, дерево) */
    public THard Hard;

    /** Жидкость, газ, очень мелкое (вода, воздух, водород, молоко) */
    public TFlow Flow;
}
