package com.tovisqr;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.image.BufferedImage;
import java.io.*;

public class SingleBarcodeToQR {

    public static void convertSingle(String barcodeValue) {
        LoggerUtil.log("SingleBarcodeToQR: 변환 시작: " + barcodeValue);

        try {
            byte[] qrBytes = generateQRCodeImage(barcodeValue, 200, 200);

            if (qrBytes.length > 0) {
                BufferedImage qrImage = ImageIO.read(new ByteArrayInputStream(qrBytes));
                try {
                    Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
                    clipboard.setContents(new ImageSelection(qrImage), null);
                    LoggerUtil.log("SingleBarcodeToQR: QR 코드 클립보드 복사 성공");
                } catch (HeadlessException | SecurityException e) {
                    LoggerUtil.log("SingleBarcodeToQR: 클립보드 복사 실패, headless 모드 확인 필요: " + e);
                }
            } else {
                LoggerUtil.log("SingleBarcodeToQR: QR 이미지 생성 실패, 바이트 배열이 비어 있음");
            }

        } catch (Exception e) {
            LoggerUtil.log("SingleBarcodeToQR: 예외 발생: " + e);
        } finally {
            LoggerUtil.log("SingleBarcodeToQR: 변환 종료: " + barcodeValue);
        }
    }

    private static byte[] generateQRCodeImage(String text, int width, int height) {
        try {
            LoggerUtil.log("QR 코드 생성 시도: " + text);
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height);
            LoggerUtil.log("BitMatrix 생성 완료: " + bitMatrix.getWidth() + "x" + bitMatrix.getHeight());

            BufferedImage qrImage = MatrixToImageWriter.toBufferedImage(bitMatrix);
            LoggerUtil.log("BufferedImage 생성 완료: " + qrImage.getWidth() + "x" + qrImage.getHeight());


            try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                ImageIO.write(qrImage, "png", baos);
                return baos.toByteArray();
            }
        } catch (WriterException e) {
            LoggerUtil.log("QRCodeWriter.encode 실패: " + e);
        } catch (IOException e) {
            LoggerUtil.log("ImageIO IOException: " + e);
        } catch (Exception e) {
            LoggerUtil.log("알 수 없는 예외 발생: " + e);
        }
        return new byte[0];
    }

    static class ImageSelection implements Transferable {
        private final Image image;

        public ImageSelection(Image image) {
            this.image = image;
        }

        @Override
        public DataFlavor[] getTransferDataFlavors() {
            return new DataFlavor[]{DataFlavor.imageFlavor};
        }

        @Override
        public boolean isDataFlavorSupported(DataFlavor flavor) {
            return DataFlavor.imageFlavor.equals(flavor);
        }

        @Override
        public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException {
            if (!DataFlavor.imageFlavor.equals(flavor)) throw new UnsupportedFlavorException(flavor);
            return image;
        }
    }
}
