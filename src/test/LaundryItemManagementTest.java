package test;
import model.*;
import manager.*;
import java.util.*;
public class LaundryItemManagementTest {
    private static int Passed;
    private static void check(boolean result,String name) { if(!result) throw new AssertionError(name); Passed++; System.out.println("PASS: "+name); }
    private static boolean rejects(Runnable action) { try { action.run(); return false; } catch(IllegalArgumentException | IllegalStateException e) { return true; } }
    public static void main(String[] args) {
        ServiceManager services=new ServiceManager();
        LaundryService wash=services.addService("Wash",30,"Wash",LaundryService.Category.WASHING);
        LaundryService iron=services.addService("Iron",15,"Iron",LaundryService.Category.IRONING,LaundryService.PricingType.PER_ITEM);
        Customer c=new Customer(1,"Test Customer","09123456789","Cebu");
        OrderManager orders=new OrderManager();
        
        LaundryItem a=new LaundryItem("Clothes",0,5,wash), b=new LaundryItem("Shirts",4,0,iron);
        check(a.calculateCharge()==150,"Weight charge");
        check(b.calculateCharge()==60,"Quantity charge");
        check(rejects(()->new LaundryItem("Bad",0,0,wash)),"Missing weight");
        check(rejects(()->new LaundryItem("Bad",0,0,iron)),"Missing quantity");
        check(rejects(()->new LaundryItem("Bad",-1,5,wash)),"Negative quantity");
        check(rejects(()->new LaundryItem("Bad",1,-1,iron)),"Negative weight");
        check(rejects(()->new LaundryItem("Bad",1,Double.NaN,wash)),"Invalid weight");
        check(rejects(()->orders.createOrder(c,Collections.emptyList())),"Empty order rejected");
        check(rejects(()->orders.createOrder(c,iron,1)),"Item pricing requires items");
       
        LaundryOrder order=orders.createOrder(c,Arrays.asList(a,b));
        check(order.getItems().size()==2 && order.getCustomer()==c,"Association");
        check(order.getWeight()==5,"Total weight");
        check(order.getTotalAmount()==210,"Combined charge");
        check(order.getStatus().equals(OrderManager.RECEIVED),"Initial status");
        check(rejects(()->a.setWeight(9)),"Recorded item locked");
        check(rejects(()->order.addItem(b)),"Recorded order items locked");
        wash.setRate(40);
        check(order.getTotalAmount()==210,"Historical charge");
        check(orders.createOrder(c,Arrays.asList(new LaundryItem("Shirts",2,0,iron))).getTotalAmount()==30,"Quantity-only order");
        System.out.println(Passed+" tests passed.");
    }
}
