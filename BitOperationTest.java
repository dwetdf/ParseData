public class BitOperationTest {
    public static void main(String[] args) {
        // 测试不同的初始状态
        testCaptureControl();
    }
    
    public static void testCaptureControl() {
        System.out.println("=== 测试捕获控制位操作 ===");
        
        // 测试场景1：当前是电视通道(0x0) + 待机状态(0x0) = 0x0
        int scenario1 = 0x0;
        System.out.println("场景1 - 电视通道+待机状态:");
        System.out.println("  初始值: 0x" + Integer.toHexString(scenario1).toUpperCase());
        
        // 设置为捕获模式
        int capture1 = (scenario1 & 0xFFFD) | 0x2;
        System.out.println("  设置捕获: 0x" + Integer.toHexString(capture1).toUpperCase() + " (应该是0x2)");
        
        // 恢复待机模式
        int standby1 = capture1 & 0xFFFD;
        System.out.println("  恢复待机: 0x" + Integer.toHexString(standby1).toUpperCase() + " (应该是0x0)");
        
        System.out.println();
        
        // 测试场景2：当前是红外通道(0x1) + 待机状态(0x0) = 0x1
        int scenario2 = 0x1;
        System.out.println("场景2 - 红外通道+待机状态:");
        System.out.println("  初始值: 0x" + Integer.toHexString(scenario2).toUpperCase());
        
        // 设置为捕获模式
        int capture2 = (scenario2 & 0xFFFD) | 0x2;
        System.out.println("  设置捕获: 0x" + Integer.toHexString(capture2).toUpperCase() + " (应该是0x3)");
        
        // 恢复待机模式
        int standby2 = capture2 & 0xFFFD;
        System.out.println("  恢复待机: 0x" + Integer.toHexString(standby2).toUpperCase() + " (应该是0x1)");
        
        System.out.println();
        
        // 测试场景3：当前是红外通道(0x1) + 黑色极性(0x4) + 待机状态(0x0) = 0x5
        int scenario3 = 0x5;
        System.out.println("场景3 - 红外通道+黑色极性+待机状态:");
        System.out.println("  初始值: 0x" + Integer.toHexString(scenario3).toUpperCase());
        
        // 设置为捕获模式
        int capture3 = (scenario3 & 0xFFFD) | 0x2;
        System.out.println("  设置捕获: 0x" + Integer.toHexString(capture3).toUpperCase() + " (应该是0x7)");
        
        // 恢复待机模式
        int standby3 = capture3 & 0xFFFD;
        System.out.println("  恢复待机: 0x" + Integer.toHexString(standby3).toUpperCase() + " (应该是0x5)");
        
        System.out.println();
        System.out.println("=== 位解析 ===");
        System.out.println("0xFFFD = " + Integer.toBinaryString(0xFFFD) + " (清除第1位的掩码)");
        System.out.println("0x2 = " + Integer.toBinaryString(0x2) + " (设置第1位的值)");
    }
} 