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
        // 從消失點 V 畫一條線經過基準人物的頭頂 (refTop)，這條線代表了空間中所有 180cm 高度的頂部軌跡
        // 將這條軌跡線與目標人物的身體直線 (頭到腳) 求交點，即可得到「如果 180cm 的人站在目標位置時，在照片中的頭頂位置」
        Point2D.Double transferredTop = getIntersection(vanishingPoint, refTop, targetTop, targetBottom);

        if (transferredTop == null) {
            return -1; // 異常情況
        }

        // 3. 計算畫面中的像素高度比例
        double targetPixelHeight = getDistance(targetTop, targetBottom);
        double transferredRefPixelHeight = getDistance(transferredTop, targetBottom);

        // 4. 利用比例算出真實身高： 目標真實身高 = 基準真實身高 * (目標像素高度 / 投影後的基準像素高度)
        return refHeight * (targetPixelHeight / transferredRefPixelHeight);
    }

    public static void main(String[] args) {
        
        // =========================================
        // 作業一：如月車站 (證明 Pinhole Camera Model)
        // =========================================
        System.out.println("【作業一：如月車站都市傳說驗證】");
        
        // 假設從照片中量測到的鐵軌座標 (請替換為你實際使用小畫家量測的座標)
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

        // 分割號區隔
        System.out.println("\n=========================================================================\n");

        // =========================================
        // 作業二：利用 Vanishing Line 測量學生身高
        // =========================================
        System.out.println("【作業二：照片中學生身高測量】");

        // 1. 定義地平線 (Vanishing Line)
        // 你需要先從照片背景中找出兩組平行線 (例如天花板邊緣、地板磁磚線) 算出兩個消失點，
        // 將這兩個消失點連起來，就是地平線 (Vanishing Line)。這裡假設你已經算出了地平線上的兩個點。
        Point2D.Double horizonP1 = new Point2D.Double(0.0, 1168.0); 
        Point2D.Double horizonP2 = new Point2D.Double(1536.0, 1168.0);

        // 2. 定義基準人物 (Just do it 衣服，180公分) 的頭腳座標
        Point2D.Double justDoItTop = new Point2D.Double(906.0, 1125.0);
        Point2D.Double justDoItBottom = new Point2D.Double(920.0, 1756.0);
        double justDoItHeight = 180.0; // 真實身高

        // 3. 定義目標人物 (要測量的同學) 的頭腳座標
        Point2D.Double targetTop = new Point2D.Double(494.0, 1137.0);
        Point2D.Double targetBottom = new Point2D.Double(493.0, 1604.0);

        // 執行身高測量計算
        double estimatedHeight = measureHeight(justDoItTop, justDoItBottom, justDoItHeight, 
                                               targetTop, targetBottom, horizonP1, horizonP2);

        if (estimatedHeight > 0) {
            System.out.printf("基準學生身高：%.1f 公分\n", justDoItHeight);
            System.out.printf("測量結果：該名目標學生的估算身高為 %.1f 公分\n", estimatedHeight);
        } else {
            System.out.println("測量失敗，請檢查座標輸入。");
        }
        
        System.out.println("\n=========================================================================");
    }
}