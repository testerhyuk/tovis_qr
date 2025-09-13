package com.tovisqr;

import com.tovisqr.ExcelBarcodeToQR;

import java.util.Scanner;

public class QRAppMain {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== QR 변환 프로그램 ===");
        System.out.println("1. 엑셀 바코드 → QR 코드 (엑셀 옆 셀에 삽입)");
        System.out.println("2. 단일 바코드 값 → QR 코드 (클립보드 복사)");
        System.out.print("번호 선택: ");
        int choice = scanner.nextInt();
        scanner.nextLine(); // 버퍼 비우기

        if (choice == 1) {
            System.out.print("엑셀 파일 경로 입력: ");
            String path = scanner.nextLine();
            ExcelBarcodeToQR.convertExcel(path);
        } else if (choice == 2) {
            System.out.print("바코드 값 입력: ");
            String barcode = scanner.nextLine();
            SingleBarcodeToQR.convertSingle(barcode);
        } else {
            System.out.println("잘못된 선택입니다.");
        }
    }
}