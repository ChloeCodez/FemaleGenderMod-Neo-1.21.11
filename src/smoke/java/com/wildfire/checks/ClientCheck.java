package com.wildfire.checks;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.api.distmarker.Dist;
import net.minecraft.client.*;
import com.wildfire.client.gui.screen.*;
import com.wildfire.common.WildfireGender;
import com.wildfire.common.config.enums.Gender;
import com.wildfire.common.entitydata.PlayerConfigHolder;

@EventBusSubscriber(modid="fgm_checks",value=Dist.CLIENT)
public class ClientCheck {
    static int tick, wait;

    static void verifyGrid(Minecraft mc, int scale) {
        var screen = (WildfireBreastUVEditorScreen)mc.screen;
        int x=5, y=(screen.height-64*scale+24)/2;
        try {
            var field=screen.getClass().getDeclaredField("selectedDirection");
            field.setAccessible(true);
            var left=new net.minecraft.client.input.MouseButtonInfo(0,0);
            var right=new net.minecraft.client.input.MouseButtonInfo(1,0);
            for (var test : new Object[][] {
                {20,16,"null"}, {20,17,"DOWN"}, {20,20,"DOWN"}, {20,21,"NORTH"},
                {24,21,"EAST"}, {19,21,"WEST"}, {21,26,"UP"}
            }) {
                int u=(int)test[0], v=(int)test[1];
                screen.mouseClicked(new net.minecraft.client.input.MouseButtonEvent(x+scale*u,y+scale*v,left),false);
                Object face=field.get(screen);
                String actual=face==null ? "null" : ((Enum<?>)face).name();
                if(!actual.equals(test[2])) throw new AssertionError("UV "+u+","+v+" expected "+test[2]+" got "+actual);
            }
            screen.mouseClicked(new net.minecraft.client.input.MouseButtonEvent(x+21*scale,y+26*scale,right),false);
            if(field.get(screen)!=null) throw new AssertionError("right-click clear");
            System.out.println("FGM_GRID_PASS gui="+mc.getWindow().getGuiScale()+" scale="+scale);
        } catch(ReflectiveOperationException e) { throw new AssertionError(e); }
    }
    static void shot(Minecraft mc,String name) {
        Screenshot.grab(mc.gameDirectory,name+".png",mc.getMainRenderTarget(),1,
            m->System.out.println("FGM_SHOT "+m.getString()));
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        Minecraft mc=Minecraft.getInstance();
        if (++wait>2000) throw new AssertionError("Timed out "+mc.screen);
        if(mc.player==null || tick==0 && mc.screen!=null)return;
        var id=mc.player.getUUID();
        switch (++tick) {
            case 30 -> {
                var config=WildfireGender.getOrAddPlayerById(id);
                config.gender().update(Gender.FEMALE);
                config.breasts().bustSize().update(0.4f);
                config.save();
                if(!config.needsSync) throw new AssertionError("direct sync flag missing");
                var check=new PlayerConfigHolder(id);
                check.loadFromDisk(false);
                if(check.gender().get()!=Gender.FEMALE || Math.abs(check.breasts().bustSize().get()-0.4f)>.001)throw new AssertionError("save/load");
                System.out.println("FGM_CONFIG_PASS");
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            }
            case 65 -> shot(mc,"fgm-player");
            case 80 -> mc.setScreen(WardrobeBrowserScreen.create(mc.player,null));
            case 100 -> {
                if(!(mc.screen instanceof WardrobeBrowserScreen))throw new AssertionError();
                shot(mc,"fgm-wardrobe");
            }
            case 115 -> mc.setScreen(new WildfireBreastCustomizationScreen(mc.screen,id));
            case 140 -> {
                if(!(mc.screen instanceof WildfireBreastCustomizationScreen))throw new AssertionError();
                shot(mc,"fgm-settings");
            }
            case 160 -> mc.setScreen(new WildfireBreastUVEditorScreen(mc.screen,id));
            case 175 -> shot(mc,"fgm-uv");
            case 180 -> verifyGrid(mc,3);
            case 190 -> { mc.options.guiScale().set(1); mc.resizeDisplay(); }
            case 205 -> shot(mc,"fgm-uv-large");
            case 210 -> verifyGrid(mc,6);
            case 225 -> mc.setScreen(null);
            case 245 -> { System.out.println("FGM_CLIENT_PASS"); mc.stop(); }
        }
    }
}
