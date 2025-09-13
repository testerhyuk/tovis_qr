package com.tovisqr;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.PrintWriter;

public class QRAppGUI extends JFrame {

    public QRAppGUI() {
        setTitle("QR 변환 프로그램");
        setSize(500, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();

        // 탭 1: 엑셀 변환
        JPanel excelPanel = new JPanel(new BorderLayout());
        JButton excelButton = new JButton("엑셀 파일 선택");
        JLabel excelLabel = new JLabel("엑셀 파일을 선택하거나 드래그하세요.");
        excelLabel.setHorizontalAlignment(SwingConstants.CENTER);

        excelPanel.setTransferHandler(new TransferHandler() {
            @Override
            public boolean canImport(TransferSupport support) {
                return support.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
            }

            @Override
            public boolean importData(TransferSupport support) {
                try {
                    java.util.List<File> files =
                            (java.util.List<File>) support.getTransferable()
                                    .getTransferData(DataFlavor.javaFileListFlavor);
                    if (!files.isEmpty()) {
                        File file = files.get(0); // 첫 번째 파일만 처리
                        ExcelBarcodeToQR.convertExcel(file.getAbsolutePath());
                        excelLabel.setText("변환 완료: " + file.getParent() + "\\" +
                                file.getName().replace(".xlsx", "_qr.xlsx"));
                        return true;
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "에러 발생: " + ex.getMessage());
                }
                return false;
            }
        });

        excelButton.addActionListener((ActionEvent e) -> {
            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                try {
                    ExcelBarcodeToQR.convertExcel(file.getAbsolutePath());
                    excelLabel.setText("변환 완료: " + file.getParent() + "\\" +
                            file.getName().replace(".xlsx", "_qr.xlsx"));
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "에러 발생: " + ex.getMessage());
                }
            }
        });

        excelPanel.add(excelButton, BorderLayout.NORTH);
        excelPanel.add(excelLabel, BorderLayout.CENTER);

        excelButton.addActionListener((ActionEvent e) -> {
            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                try {
                    ExcelBarcodeToQR.convertExcel(file.getAbsolutePath());
                    excelLabel.setText("변환 완료: " + file.getName() + "_qr.xlsx");
                    excelLabel.setText("변환 완료: " + file.getParent() + "\\"
                            + file.getName().replace(".xlsx", "_qr.xlsx"));
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "에러 발생: " + ex.getMessage());
                }
            }
        });

        excelPanel.add(excelButton, BorderLayout.NORTH);
        excelPanel.add(excelLabel, BorderLayout.CENTER);

        // 탭 2: 단일 변환
        JPanel singlePanel = new JPanel(new BorderLayout());
        JTextField barcodeField = new JTextField();
        JButton generateButton = new JButton("QR 생성 & 복사");
        JLabel singleLabel = new JLabel("바코드 값을 입력하세요.");
        singleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        generateButton.addActionListener((ActionEvent e) -> {
            String barcodeValue = barcodeField.getText().trim();
            if (!barcodeValue.isEmpty()) {
                try {
                    SingleBarcodeToQR.convertSingle(barcodeValue);
                    singleLabel.setText("클립보드에 QR 코드 복사 완료!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "에러 발생: " + ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(this, "바코드 값을 입력하세요.");
            }
        });

        singlePanel.add(barcodeField, BorderLayout.NORTH);
        singlePanel.add(generateButton, BorderLayout.CENTER);
        singlePanel.add(singleLabel, BorderLayout.SOUTH);

        // 탭 추가
        tabbedPane.addTab("엑셀 변환", excelPanel);
        tabbedPane.addTab("단일 변환", singlePanel);

        add(tabbedPane);
    }

    public static void main(String[] args) {
        // 배포용 MSI에서도 Headless 문제 방지
        System.setProperty("java.awt.headless", "false");
        LoggerUtil.log("headless: " + System.getProperty("java.awt.headless"));

        SwingUtilities.invokeLater(() -> {
            try {
                new QRAppGUI().setVisible(true);
            } catch (Exception ex) {
                ex.printStackTrace(); // IDE 외 실행 시 콘솔 안 보일 수 있음
                try (PrintWriter pw = new PrintWriter("error.log")) {
                    ex.printStackTrace(pw);
                } catch (Exception ignored) {}
                JOptionPane.showMessageDialog(null, "실행 오류: " + ex.getMessage());
            }
        });
    }
}
