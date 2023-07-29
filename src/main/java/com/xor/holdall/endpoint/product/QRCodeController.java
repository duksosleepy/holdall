package com.xor.holdall.endpoint.product;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.repository.product.ProductRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Objects;

@RestController
@RequestMapping("/secured/qrcode")
public class QRCodeController {
    private static final int QR_CODE_WIDTH = 300;
    private static final int QR_CODE_HEIGHT = 300;
    private static final String FILE_FORMAT = "png";

    private final ProductRepository productRepository;

    public QRCodeController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }


    @GetMapping(value = "/{productId}", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<ByteArrayResource> getQRCode(@PathVariable long productId, @Value("${xor.app.url}")String domainURL) throws IOException, WriterException {
        Product product = productRepository.findById(productId).orElse(null);
        if (Objects.isNull(product)) {
            return ResponseEntity.badRequest().build();
        }

        String link = domainURL + "product-view/" + product.getSeoDetails().getPermanentLink();
        BufferedImage qrCodeImage = generateQRCode(link);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(qrCodeImage, "png", baos);

        return ResponseEntity.ok()
                .contentLength(baos.size())
                .contentType(MediaType.IMAGE_PNG)
                .body(new ByteArrayResource(baos.toByteArray()));
    }

    private static BufferedImage generateQRCode(String link) throws WriterException {
        BitMatrix bitMatrix = new MultiFormatWriter().encode(link, BarcodeFormat.QR_CODE,
                QR_CODE_WIDTH, QR_CODE_HEIGHT, getQRCodeHints());
        return toBufferedImage(bitMatrix);
    }

    private static BufferedImage toBufferedImage(BitMatrix matrix) {
        int width = matrix.getWidth();
        int height = matrix.getHeight();
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                image.setRGB(x, y, matrix.get(x, y) ? 0x000000 : 0xFFFFFF);
            }
        }
        return image;
    }

    private static java.util.Map<EncodeHintType, Object> getQRCodeHints() {
        java.util.Map<EncodeHintType, Object> hints = new java.util.EnumMap<>(EncodeHintType.class);
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.L);
        return hints;
    }

}
