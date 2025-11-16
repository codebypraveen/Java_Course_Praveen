import java.lang.*;
import java.util.*;

public class cuboid
{
  public static void main(String args[])
  {
    Scanner sc=new Scanner(System.in); 
    int length, breadth, height;
    int volume, totalArea;

    System.out.println("Enter length, breadth, height ");
    length=sc.nextInt();
    breadth=sc.nextInt();
    height=sc.nextInt();
   
   volume=length*breadth*height;
   totalArea=2*(length*breadth+length*height+breadth*height);
   
   System.out.println("volume is "+volume);
   System.out.println("Total Area is "+totalArea);
     

  }



}