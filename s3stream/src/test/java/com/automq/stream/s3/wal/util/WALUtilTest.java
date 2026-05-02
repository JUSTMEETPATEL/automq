package com.automq.stream.s3.wal.util;

import com.automq.stream.s3.wal.exception.WALCapacityMismatchException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.Assertions;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

public class WALUtilTest {

    @TempDir
    File tempDir;

    @Test
    public void testCreateFileSuccessNewFile() throws IOException {
        File newFile = new File(tempDir, "new.dat");
        
        RandomAccessFile raf = WALUtil.createFile(newFile.getAbsolutePath(), 1024, "rw");
        
        Assertions.assertEquals(1024, raf.length());
        raf.close();
        
        Assertions.assertTrue(newFile.exists());
        try (RandomAccessFile raf2 = new RandomAccessFile(newFile, "r")) {
            Assertions.assertEquals(1024, raf2.length());
        }
    }

    @Test
    public void testCreateFileWithExistingEmptyFile() throws IOException {
        File existingFile = new File(tempDir, "empty.dat");
        try (RandomAccessFile raf = new RandomAccessFile(existingFile, "rw")) {
            raf.setLength(0);
        }
        
        RandomAccessFile raf = WALUtil.createFile(existingFile.getAbsolutePath(), 2048, "rw");
        
        Assertions.assertEquals(2048, raf.length());
        raf.close();
    }

    @Test
    public void testCreateFileThrowsOnCapacityMismatch() throws IOException {
        File existingFile = new File(tempDir, "mismatch.dat");
        try (RandomAccessFile raf = new RandomAccessFile(existingFile, "rw")) {
            raf.setLength(500);
        }
        
        Assertions.assertThrows(WALCapacityMismatchException.class, () -> {
            WALUtil.createFile(existingFile.getAbsolutePath(), 1024, "rw");
        });
        
        try (RandomAccessFile raf = new RandomAccessFile(existingFile, "r")) {
            Assertions.assertEquals(500, raf.length());
        }
    }

    @Test
    public void testCreateFileWithExistingSameSize() throws IOException {
        File existingFile = new File(tempDir, "sameSize.dat");
        try (RandomAccessFile raf = new RandomAccessFile(existingFile, "rw")) {
            raf.setLength(1024);
        }
        
        RandomAccessFile raf = WALUtil.createFile(existingFile.getAbsolutePath(), 1024, "rw");
        
        Assertions.assertEquals(1024, raf.length());
        raf.close();
    }
}