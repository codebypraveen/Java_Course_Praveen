import java.lang.*;
import java.util.*;

class ReadKeyBoard
{
   public static void main(String args[])
   {
       
    Scanner S=new scanner(System.in);
     int a, b, c;
     System.out.println("Enter two no:");
     a=S.nextInt();
     b=S.nextInt();
     c=a+b;
     System.out.println("Sum is" +c);

   }
}