import java.awt.geom.Point2D;

public class Onclass_JAVA_0407 {

    /**
     * 核心數學模組：利用克拉瑪公式 (Cramer's Rule) 計算兩條直線的交點
     * 直線 1 由 p1, p2 組成；直線 2 由 p3, p4 組成
     */
    public static Point2D.Double getIntersection(Point2D.Double p1, Point2D.Double p2, 
                                                 Point2D.Double p3, Point2D.Double p4) {
        // 直線 1: A1x + B1y = C1
        double A1 = p2.y - p1.y;
        double B1 = p1.x - p2.x;
        double C1 = A1 * p1.x + B1 * p1.y;

        // 直線 2: A2x + B2y = C2
        double A2 = p4.y - p3.y;
        double B2 = p3.x - p4.x;
        double C2 = A2 * p3.x + B2 * p3.y;

        double det = A1 * B2 - A2 * B1;

        if (Math.abs(det) < 1e-6) {
            // 行列式趨近於 0，代表兩線平行，沒有交點
            return null;
        } else {
            double x = (B2 * C1 - B1 * C2) / det;
            double y = (A1 * C2 - A2 * C1) / det;
            return new Point2D.Double(x, y);
        }
    }

    /**
     * 計算兩點之間的歐幾里得距離 (像素距離)
     */
    public static double getDistance(Point2D.Double p1, Point2D.Double p2) {
        return Math.sqrt(Math.pow(p1.x - p2.x, 2) + Math.pow(p1.y - p2.y, 2));
    }

    /**
     * 身高測量模組：利用消失線 (Vanishing Line) 與交比原理估算身高
     */
    public static double measureHeight(Point2D.Double refTop, Point2D.Double refBottom, double refHeight,
                                       Point2D.Double targetTop, Point2D.Double targetBottom,
                                       Point2D.Double horizonP1, Point2D.Double horizonP2) {
        
        // 1. 找出兩人腳底連線與地平線 (消失線) 的交點 (即地面上的消失點 V)
        Point2D.Double vanishingPoint = getIntersection(refBottom, targetBottom, horizonP1, horizonP2);
        
        if (vanishingPoint == null) {
            System.out.println("警告：腳底連線與地平線平行，無法投影。");
            return -1;
        }

        // 2. 將基準身高投影到目標人物的位置上
        Point2D.Double transferredTop = getIntersection(vanishingPoint, refTop, targetTop, targetBottom);

        if (transferredTop == null) {
            return -1; // 異常情況
        }

        // 3. 計算畫面中的像素高度比例
        double targetPixelHeight = getDistance(targetTop, targetBottom);
        double transferredRefPixelHeight = getDistance(transferredTop, targetBottom);

        // 4. 利用比例算出真實身高
        return refHeight * (targetPixelHeight / transferredRefPixelHeight);
    }

    public static void main(String[] args) {
        
        // =========================================
        // 作業一：如月車站 (證明 Pinhole Camera Model)
        // =========================================
        System.out.println("【作業一：如月車站都市傳說驗證】");
        
        Point2D.Double leftTrackP1 = new Point2D.Double(384.0, 517.0);
        Point2D.Double leftTrackP2 = new Point2D.Double(202.0, 309.0);
        Point2D.Double rightTrackP1 = new Point2D.Double(542.0, 517.0);
        Point2D.Double rightTrackP2 = new Point2D.Double(219.0, 309.0);

        Point2D.Double trainVanishingPoint = getIntersection(leftTrackP1, leftTrackP2, rightTrackP1, rightTrackP2);

        if (trainVanishingPoint != null) {
            System.out.printf("計算結果：兩條鐵軌延伸線精準交會於消失點 (%.2f, %.2f)\n", trainVanishingPoint.x, trainVanishingPoint.y);
            System.out.println("證明結論：照片中的透視關係符合 Pinhole Camera Model 的物理法則，此為現實三維空間的投影，破解了異世界的傳說。");
        } else {
            System.out.println("計算結果：找不到交點。");
        }

        System.out.println("\n=========================================================================\n");

        // =========================================
        // 作業二：利用 Vanishing Line 測量學生身高 (照片一)
        // =========================================
        System.out.println("【作業二：照片中學生身高測量 - 第一張照片】");

        Point2D.Double horizonP1 = new Point2D.Double(0.0, 1168.0); 
        Point2D.Double horizonP2 = new Point2D.Double(1536.0, 1168.0);

        Point2D.Double justDoItTop = new Point2D.Double(906.0, 1125.0);
        Point2D.Double justDoItBottom = new Point2D.Double(920.0, 1756.0);
        double justDoItHeight = 180.0; 

        Point2D.Double targetTop = new Point2D.Double(494.0, 1137.0);
        Point2D.Double targetBottom = new Point2D.Double(493.0, 1604.0);

        double estimatedHeight1 = measureHeight(justDoItTop, justDoItBottom, justDoItHeight, 
                                               targetTop, targetBottom, horizonP1, horizonP2);

        if (estimatedHeight1 > 0) {
            System.out.printf("基準學生身高：%.1f 公分\n", justDoItHeight);
            System.out.printf("測量結果：第一張照片目標學生的估算身高為 %.1f 公分\n", estimatedHeight1);
        } else {
            System.out.println("測量失敗，請檢查座標輸入。");
        }

        System.out.println("\n=========================================================================\n");

        // =========================================
        // 作業三：利用 Vanishing Line 測量學生身高 (照片二)
        // =========================================
        System.out.println("【作業三：照片中學生身高測量 - 第二張照片】");

        // ⚠️ 請在這裡填入「第二張照片」的座標 ⚠️
        Point2D.Double horizon2P1 = new Point2D.Double(0.0, 1004.0); // 假設同一場景地平線不變，若有變請修改
        Point2D.Double horizon2P2 = new Point2D.Double(1536.0, 1004.0);

        // 第二張照片中的基準人物座標 (可能因為站位改變而不同)
        Point2D.Double justDoIt2Top = new Point2D.Double(837.0, 939.0); // 請替換
        Point2D.Double justDoIt2Bottom = new Point2D.Double(841.0, 1294.0); // 請替換
        
        // 第二張照片中要測量的新同學座標
        Point2D.Double target2Top = new Point2D.Double(660.0, 934.0); // 請替換
        Point2D.Double target2Bottom = new Point2D.Double(672.0, 1432.0); // 請替換

        // 執行第二張照片的身高測量計算
        // (如果你的 justDoIt2 座標還是填 0.0，這裡會算出異常值，記得要補上真實座標喔！)
        double estimatedHeight2 = measureHeight(justDoIt2Top, justDoIt2Bottom, justDoItHeight, 
                                               target2Top, target2Bottom, horizon2P1, horizon2P2);

        // 簡單防呆機制，避免一開始沒改座標印出錯誤訊息
        if (justDoIt2Top.x == 0.0 && justDoIt2Top.y == 0.0) {
             System.out.println("請記得將程式碼中的「第二張照片」變數 (justDoIt2Top 等) 替換為實際座標。");
        } else if (estimatedHeight2 > 0) {
            System.out.printf("測量結果：第二張照片目標學生的估算身高為 %.1f 公分\n", estimatedHeight2);
        } else {
            System.out.println("測量失敗，請檢查座標輸入。");
        }
        
        System.out.println("\n=========================================================================");
    }
}