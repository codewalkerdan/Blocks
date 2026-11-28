package com.rvandoosselaer.blocks.examples;

import com.jme3.app.Application;
import com.jme3.asset.DesktopAssetManager;
import com.jme3.system.JmeContext;
import com.simsilica.lemur.GuiGlobals;
import com.simsilica.lemur.style.BaseStyles;
import org.junit.jupiter.api.Test;

import javax.script.ScriptEngineManager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlassStyleTest {

    @Test
    void loadsGlassStyle() {
        assertNotNull(new ScriptEngineManager().getEngineByName("groovy"));

        Application app = mock(Application.class);
        JmeContext context = mock(JmeContext.class);
        when(context.getType()).thenReturn(JmeContext.Type.Headless);
        when(app.getContext()).thenReturn(context);
        when(app.getAssetManager()).thenReturn(new DesktopAssetManager(true));

        GuiGlobals.initialize(app);
        BaseStyles.loadGlassStyle();
        GuiGlobals.getInstance().getStyles().setDefaultStyle(BaseStyles.GLASS);
        assertEquals(BaseStyles.GLASS, GuiGlobals.getInstance().getStyles().getDefaultStyle());
    }
}