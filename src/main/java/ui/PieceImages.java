package ui;

import domain.piece.*;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.awt.*;
import java.awt.image.BaseMultiResolutionImage;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.*;

final class PieceImages {
    private static final String IMAGE_FOLDER = "/images/";
    private static final int RETINA_FACTOR = 2;
    private static final Map<PieceType, String> WHITE_SYMBOLS = Map.of(
            PieceType.KING, "♔", PieceType.QUEEN, "♕", PieceType.ROOK, "♖",
            PieceType.BISHOP, "♗", PieceType.KNIGHT, "♘", PieceType.PAWN, "♙");
    private static final Map<PieceType, String> BLACK_SYMBOLS = Map.of(
            PieceType.KING, "♚", PieceType.QUEEN, "♛", PieceType.ROOK, "♜",
            PieceType.BISHOP, "♝", PieceType.KNIGHT, "♞", PieceType.PAWN, "♟");

    private final Map<String, BufferedImage> originals = new HashMap<>();
    private final Map<String, ImageIcon> scaledIcons = new HashMap<>();
    private int scaledSize;

    ImageIcon iconFor(Piece piece, int size) {
        if (size != scaledSize) {
            scaledIcons.clear();
            scaledSize = size;
        }
        return scaledIcons.computeIfAbsent(imageName(piece), name -> scaledIcon(name, piece, size));
    }

    private ImageIcon scaledIcon(String name, Piece piece, int size) {
        BufferedImage original = originals.computeIfAbsent(name, PieceImages::load);
        Image sharpImage = new BaseMultiResolutionImage(
                scale(original, size), scale(original, size * RETINA_FACTOR));
        return new ImageIcon(sharpImage, symbolFor(piece));
    }

    private static BufferedImage load(String name) {
        String path = IMAGE_FOLDER + name + ".png";
        try (InputStream stream = PieceImages.class.getResourceAsStream(path)) {
            if (stream == null) {
                throw new IllegalStateException("missing piece image: " + path);
            }
            return ImageIO.read(stream);
        } catch (IOException exception) {
            throw new UncheckedIOException("cannot read piece image: " + path, exception);
        }
    }

    private static BufferedImage scale(BufferedImage source, int size) {
        BufferedImage current = source;
        while (current.getWidth() / 2 > size) {
            current = resize(current, current.getWidth() / 2);
        }
        return resize(current, size);
    }

    private static BufferedImage resize(BufferedImage source, int size) {
        BufferedImage resized = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = resized.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics.drawImage(source, 0, 0, size, size, null);
        graphics.dispose();
        return resized;
    }

    private static String imageName(Piece piece) {
        return lowerCase(piece.getColor()) + "_" + lowerCase(piece.getType());
    }

    private static String lowerCase(Enum<?> value) {
        return value.name().toLowerCase(Locale.ROOT);
    }

    private static String symbolFor(Piece piece) {
        Map<PieceType, String> symbols = piece.getColor() == PieceColor.WHITE ? WHITE_SYMBOLS : BLACK_SYMBOLS;
        return symbols.get(piece.getType());
    }
}
