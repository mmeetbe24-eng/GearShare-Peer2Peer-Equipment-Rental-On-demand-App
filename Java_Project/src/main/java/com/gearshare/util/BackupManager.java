package com.gearshare.util;

import com.gearshare.domain.model.Booking;
import java.io.*;
import java.util.List;
import java.util.logging.Logger;

/**
 * Unit 3: File Handling & Object Serialization / Deserialization.
 * Demonstrates:
 * - Byte Streams (FileInputStream, FileOutputStream)
 * - Object Streams (ObjectInputStream, ObjectOutputStream)
 * - Persisting complex in-memory objects to a binary snapshot
 */
public class BackupManager {
    private static final Logger logger = LoggerUtil.getLogger(BackupManager.class);
    private static final String DEFAULT_BACKUP_PATH = "gearshare-backup.ser";

    /**
     * Serializes a list of Bookings to disk using ObjectOutputStream.
     */
    public static synchronized void exportBackup(List<Booking> bookings, String filepath) throws IOException {
        String target = (filepath != null && !filepath.isBlank()) ? filepath : DEFAULT_BACKUP_PATH;
        try (FileOutputStream fos = new FileOutputStream(target);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(bookings);
            logger.info(String.format("Successfully serialized %d bookings to %s", bookings.size(), target));
        } catch (IOException e) {
            logger.severe("Serialization error during exportBackup: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Deserializes a list of Bookings from disk using ObjectInputStream.
     */
    @SuppressWarnings("unchecked")
    public static synchronized List<Booking> importBackup(String filepath) throws IOException, ClassNotFoundException {
        String target = (filepath != null && !filepath.isBlank()) ? filepath : DEFAULT_BACKUP_PATH;
        File file = new File(target);
        if (!file.exists()) {
            logger.warning("Backup file does not exist: " + target);
            return List.of();
        }

        try (FileInputStream fis = new FileInputStream(file);
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            List<Booking> data = (List<Booking>) ois.readObject();
            logger.info(String.format("Successfully deserialized %d bookings from %s", data.size(), target));
            return data;
        } catch (IOException | ClassNotFoundException e) {
            logger.severe("Deserialization error during importBackup: " + e.getMessage());
            throw e;
        }
    }
}
