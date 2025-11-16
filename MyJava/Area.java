import java.lang.*;
import java.util.*;

public class Area
{
   public static void main(String args[])
   { 
     float base, height, area;
     System.out.println("Give base and height: ");
     Scanner sc=new Scanner(System.in);
     base=sc.nextFloat();
     height=sc.nextFloat();
     
     area=base*height/2;
     System.out.println("your area is " +area);
   
    }



} 