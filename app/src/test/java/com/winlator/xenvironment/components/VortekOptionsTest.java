package com.winlator.xenvironment.components;

import com.winlator.container.GraphicsDrivers;
import com.winlator.core.KeyValueSet;

import org.junit.Test;
import static org.junit.Assert.*;

// Goal: verify exposedDeviceExtensions splits on ":" to match VortekConfigDialog and
// GraphicsDrivers.parseConfigs. Method: parse colon-joined, single, default, empty, and
// null configs directly and through GraphicsDrivers.parseConfigs.
public class VortekOptionsTest {
    @Test public void colonJoinedExtensionsSplitIntoIndividualNames() {
        KeyValueSet config = new KeyValueSet(
                "vkMaxVersion=1.3,exposedDeviceExtensions=VK_KHR_swapchain:VK_KHR_maintenance1");
        assertArrayEquals(
                new String[]{"VK_KHR_swapchain", "VK_KHR_maintenance1"},
                VortekRendererComponent.Options.parseExposedDeviceExtensions(config));
    }

    @Test public void singleExtensionReturnsOneElementArray() {
        KeyValueSet config = new KeyValueSet("exposedDeviceExtensions=VK_KHR_swapchain");
        assertArrayEquals(
                new String[]{"VK_KHR_swapchain"},
                VortekRendererComponent.Options.parseExposedDeviceExtensions(config));
    }

    @Test public void roundTripThroughGraphicsDriversParseConfigs() {
        String raw = "vkMaxVersion=1.3,"
                + "exposedDeviceExtensions=VK_KHR_swapchain:VK_EXT_debug_utils"
                + "|glMaxVersion=3.2";
        KeyValueSet[] configs = GraphicsDrivers.parseConfigs("vortek,gladio", raw);
        assertArrayEquals(
                new String[]{"VK_KHR_swapchain", "VK_EXT_debug_utils"},
                VortekRendererComponent.Options.parseExposedDeviceExtensions(configs[0]));
        assertEquals("3.2", configs[1].get("glMaxVersion"));
    }

    @Test public void allValueReturnsNull() {
        KeyValueSet config = new KeyValueSet("exposedDeviceExtensions=all");
        assertNull(VortekRendererComponent.Options.parseExposedDeviceExtensions(config));
    }

    @Test public void missingOrEmptyValueReturnsNull() {
        assertNull(VortekRendererComponent.Options.parseExposedDeviceExtensions(
                new KeyValueSet("vkMaxVersion=1.3")));
        assertNull(VortekRendererComponent.Options.parseExposedDeviceExtensions(
                new KeyValueSet("exposedDeviceExtensions=")));
        assertNull(VortekRendererComponent.Options.parseExposedDeviceExtensions(
                new KeyValueSet()));
        assertNull(VortekRendererComponent.Options.parseExposedDeviceExtensions(null));
    }
}
