package kontur.client;

import kontur.Kontur;
import kontur.equipment.Station;
import kontur.simulation.Survey;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

final class Monitor extends Screen {
    private final BlockPos pos;
    Monitor(BlockPos pos) { super(Component.literal("ИП-41")); this.pos=pos.immutable(); }
    public boolean isPauseScreen() { return false; }
    public void tick() {
        if (minecraft.level==null || minecraft.player==null || !minecraft.level.getBlockState(pos).is(Kontur.STATION.get())
            || minecraft.player.distanceToSqr(pos.getCenter())>64) onClose();
    }
    public void render(GuiGraphics g,int mx,int my,float dt) {
        var state=minecraft.level.getBlockState(pos);
        if (!state.is(Kontur.STATION.get())) return;
        int n=state.getValue(Station.PHASE);
        boolean signal=Station.signal(minecraft.level,pos);
        int mint=0xffa6f1bc, amber=0xffffb761;
        renderBackground(g);
        g.pose().pushPose();
        g.pose().translate(width/2-137,height/2-83,0);
        g.fill(0,0,274,166,0xff232824);
        g.fill(2,2,272,164,0xffa29e83);
        g.fill(6,6,268,160,0xff454c45);
        g.drawString(font,"К.О.Н.Т.У.Р.     /     ИП–41",15,14,0xffeee6ce);
        g.drawString(font,signal?"● СИГНАЛ":"○ ПОИСК",198,14,signal?mint:amber);
        g.fill(13,30,261,123,0xff0c211d);
        for(int x=17;x<258;x+=12) g.fill(x,34,x+1,119,0xff193931);
        for(int y=34;y<120;y+=12) g.fill(17,y,258,y+1,0xff193931);
        for(int x=0;x<236;x++) {
            double t=x+(Survey.running(n)?minecraft.level.getGameTime()*2:0);
            int y=66+(int)(signal?Math.sin(t*.19)*(10+8*Math.cos(t*.053)):0);
            g.fill(19+x,y,20+x,y+2,mint);
        }
        String label=n==0?"ГОТОВ":n==Survey.LOST?"НЕТ ДАННЫХ":n==Survey.COMPLETE?"ЗАПИСАНО":"ИЗМЕРЕНИЕ";
        g.drawString(font,label,21,99,n==Survey.LOST?amber:mint);
        for(int i=0;i<10;i++) g.fill(133+i*12,98,143+i*12,108,n>i+1 && n!=Survey.LOST?mint:0xff38564e);
        g.drawString(font,"ESC  Выход     Shift + ПКМ  Пуск снаружи",15,137,0xffeee6ce);
        g.pose().popPose();
    }
}
