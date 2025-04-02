package com.mrg.propertyweb.util;

import com.mrg.propertyweb.exceptions.CustomException;
import com.mrg.propertyweb.exceptions.DoesNotExistException;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import javax.imageio.ImageIO;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 *
 * @author Yohan
 */
public class FileUtil {

    private static final int THUMBNAIL_WIDTH = 300;

    public static void copyFile(File source, String fileSource) throws IOException {
        Path target = Path.of(fileSource);
        Files.createDirectories(target.getParent());
        Files.copy(source.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
    }

    public static void createThumbnail(File inputImageFile, String targetSource) throws CustomException {
        try {

            if (!inputImageFile.exists()) {
                throw new DoesNotExistException("Input Image does not exists. Input image source : " + inputImageFile.getName());
            }

            File graphicThumFile = new File(targetSource);
            graphicThumFile.getParentFile().mkdirs();

            BufferedImage img = ImageIO.read(inputImageFile);
            double imgRatio = (double) img.getHeight() / (double) img.getWidth();
            int thumbnailHeight = (int) (imgRatio * THUMBNAIL_WIDTH);
            BufferedImage thumb = new BufferedImage(THUMBNAIL_WIDTH, thumbnailHeight, BufferedImage.TYPE_4BYTE_ABGR);
            Graphics2D g2d = (Graphics2D) thumb.getGraphics();
            g2d.drawImage(img, 0, 0,
                    thumb.getWidth(),
                    thumb.getHeight(),
                    0, 0,
                    img.getWidth(),
                    img.getHeight(),
                    null);
            g2d.dispose();
            ImageIO.write(thumb, "png", graphicThumFile);

            img.flush();
            thumb.flush();

        } catch (IOException ex) {
            throw new CustomException(525, "Thumbnail image save error.", "ThumbnailImagesSaveFailed", "Thumbnail image save error");
        }

    }

    public static File createPreviewImage(File inputImageFile, String documentId) throws CustomException {
        try {

            if (!inputImageFile.exists()) {
                throw new DoesNotExistException("Input Image does not exists. Input image source : " + inputImageFile.getName());
            }

            String previewSource = DataUtil.MEDIA_BASE_PATH + "/" + documentId + "/preview/" + documentId + ".png";

            File graphicThumFile = new File(previewSource);
            graphicThumFile.getParentFile().mkdirs();

            BufferedImage img = ImageIO.read(inputImageFile);
            double imgRatio = (double) img.getHeight() / (double) img.getWidth();
            int thumbnailHeight = (int) (imgRatio * 500);
            BufferedImage thumb = new BufferedImage(500, thumbnailHeight, BufferedImage.TYPE_4BYTE_ABGR);
            Graphics2D g2d = (Graphics2D) thumb.getGraphics();

            // Create a rounded rectangle clip
            g2d.setClip(new RoundRectangle2D.Float(0, 0, thumb.getWidth(), thumb.getHeight(), 50, 50));

            g2d.drawImage(img, 0, 0,
                    thumb.getWidth(),
                    thumb.getHeight(),
                    0, 0,
                    img.getWidth(),
                    img.getHeight(),
                    null);

            g2d.dispose();
            ImageIO.write(thumb, "png", graphicThumFile);

            img.flush();
            thumb.flush();
            return graphicThumFile;

        } catch (IOException ex) {
            throw new CustomException(525, "Preview image save error.", "PreviewImagesSaveFailed", "Preview image save error");
        }

    }

    public static void deleteFile(String filePath) {
        try {
            File file = new File(filePath);
            if (file.exists()) {
                if (file.isDirectory()) {
                    deleteContents(file);
                }
                file.delete();
            }
        } catch (Exception e) {
            throw e;
        }
    }

    public static void deleteContents(File folder) {
        File[] files = folder.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    deleteContents(file);
                }
                file.delete();
            }
        }
    }
}
