package com.winlator.container;

import com.winlator.core.FileUtils;

import org.json.JSONObject;
import org.junit.Test;

import java.io.File;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;

public class ContainerRuntimeTypeTest {
    @Test
    public void persistsProtonRuntimeFamily() throws Exception {
        File directory = Files.createTempDirectory("container-runtime-type").toFile();
        try {
            Container source = new Container(1);
            source.setRootDir(directory);
            source.setRuntimeId("exp-cachyos-11.0-20261005-x86_64");
            source.setRuntimeType("proton");
            source.saveData();

            JSONObject saved = new JSONObject(FileUtils.readString(source.getConfigFile()));
            Container restored = new Container(1);
            restored.setRootDir(directory);
            restored.loadData(saved);

            assertEquals("exp-cachyos-11.0-20261005-x86_64", restored.getRuntimeId());
            assertEquals("proton", restored.getRuntimeType());
        }
        finally {
            FileUtils.delete(directory);
        }
    }

    @Test
    public void treatsLegacyExternalRuntimeAsWine() throws Exception {
        File directory = Files.createTempDirectory("container-legacy-runtime").toFile();
        try {
            Container source = new Container(1);
            source.setRootDir(directory);
            source.setRuntimeId("wine-custom-11");
            source.saveData();

            JSONObject saved = new JSONObject(FileUtils.readString(source.getConfigFile()));
            saved.remove("runtimeType");
            Container restored = new Container(1);
            restored.setRootDir(directory);
            restored.loadData(saved);

            assertEquals("wine", restored.getRuntimeType());
        }
        finally {
            FileUtils.delete(directory);
        }
    }
}
