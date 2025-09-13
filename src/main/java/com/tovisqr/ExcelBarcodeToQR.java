package com.tovisqr;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.regex.Pattern;

public class ExcelBarcodeToQR {

    private static final Pattern BARCODE_PATTERN = Pattern.compile("^\\*.+\\*$");

    public static void main(String[] args) {
        if (args.length < 1) {
            LoggerUtil.log("ExcelBarcodeToQR: 사용법: java ExcelBarcodeToQR <엑셀파일경로>");
            return;
        }
        String inputFile = args[0];

        LoggerUtil.log("ExcelBarcodeToQR: 변환 시작: " + inputFile);
        convertExcel(inputFile);
    }

    public static void convertExcel(String inputFile) {
        File input = new File(inputFile);
        if (!input.exists()) {
            LoggerUtil.log("ExcelBarcodeToQR: 파일이 존재하지 않습니다: " + inputFile);
            return;
        }

        // 드래그앤드롭 시 .lnk 처리
        if (input.getName().toLowerCase().endsWith(".lnk")) {
            input = resolveShortcut(input);
        }

        // 항상 로그인 계정 Documents/TovisQR 경로 사용
        String userDocFolder = System.getenv("USERPROFILE") + "\\Documents\\TovisQR";
        File folder = new File(userDocFolder);
        if (!folder.exists()) folder.mkdirs();

        String outputFile = new File(folder, input.getName().replace(".xlsx", "_qr.xlsx")).getAbsolutePath();

        try (FileInputStream fis = new FileInputStream(input);
             Workbook workbook = new XSSFWorkbook(fis)) {

            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                Sheet sheet = workbook.getSheetAt(i);
                LoggerUtil.log("ExcelBarcodeToQR: 시트 처리 시작: " + sheet.getSheetName());

                Drawing<?> drawing = sheet.createDrawingPatriarch();
                CreationHelper helper = workbook.getCreationHelper();

                for (Row row : sheet) {
                    for (Cell cell : row) {
                        String value = "";
                        if (cell.getCellType() == CellType.STRING) {
                            value = cell.getStringCellValue();
                        } else if (cell.getCellType() == CellType.NUMERIC) {
                            value = String.valueOf(cell.getNumericCellValue());
                        }

                        LoggerUtil.log("ExcelBarcodeToQR: 셀 값: " + value);

                        if (value != null && BARCODE_PATTERN.matcher(value).matches()) {
                            String cleanValue = value.replaceAll("^\\*|\\*$", "");
                            byte[] qrImageBytes = generateQRCodeImage(cleanValue, 150, 150);
                            int pictureIdx = workbook.addPicture(qrImageBytes, Workbook.PICTURE_TYPE_PNG);

                            ClientAnchor anchor = helper.createClientAnchor();
                            anchor.setCol1(cell.getColumnIndex());
                            anchor.setRow1(row.getRowNum());
                            anchor.setCol2(cell.getColumnIndex() + 1);
                            anchor.setRow2(row.getRowNum() + 1);

                            Picture pict = drawing.createPicture(anchor, pictureIdx);
                            pict.resize(1.0);

                            cell.setCellValue("");
                            LoggerUtil.log("ExcelBarcodeToQR: 셀 QR 생성: " + cleanValue);
                        }
                    }
                }
            }

            try (FileOutputStream fos = new FileOutputStream(outputFile)) {
                workbook.write(fos);
                LoggerUtil.log("ExcelBarcodeToQR: Workbook 저장 성공: " + outputFile);
            } catch (IOException e) {
                LoggerUtil.log("ExcelBarcodeToQR: Workbook 저장 실패: " + e);
            }

        } catch (Exception e) {
            StringWriter sw = new StringWriter();
            e.printStackTrace(new PrintWriter(sw));
            LoggerUtil.log("ExcelBarcodeToQR: 변환 중 예외 발생: " + sw.toString());
        } finally {
            LoggerUtil.log("ExcelBarcodeToQR: 변환 종료: " + outputFile);
        }
    }

    private static byte[] generateQRCodeImage(String text, int width, int height) throws WriterException, IOException {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height);
        BufferedImage qrImage = MatrixToImageWriter.toBufferedImage(bitMatrix);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            ImageIO.write(qrImage, "png", baos);
            return baos.toByteArray();
        }
    }

    // .lnk 바로가기 해석
    private static File resolveShortcut(File shortcut) {
        try {
            Process process = new ProcessBuilder("powershell",
                    "-command",
                    "(New-Object -ComObject WScript.Shell).CreateShortcut('" + shortcut.getAbsolutePath() + "').TargetPath")
                    .redirectErrorStream(true)
                    .start();

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String realPath = reader.readLine();
                if (realPath != null && !realPath.isEmpty()) {
                    LoggerUtil.log("ExcelBarcodeToQR: 바로가기 해석됨: " + realPath);
                    return new File(realPath);
                }
            }
        } catch (Exception e) {
            LoggerUtil.log("ExcelBarcodeToQR: 바로가기 해석 실패: " + e.getMessage());
        }
        return shortcut;
    }
}
