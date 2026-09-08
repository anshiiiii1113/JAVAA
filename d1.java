import java.util.Scanner;
public class d1 {
    public static void main(String[] args){
         Scanner sc = new Scanner(System.in);
       int [][] arr =new int[3][3];
       int [][] arr2=new int[3][3];
       int [][] sum =new int[3][3];
       for(int i=0;i<3;i++){
        for(int j=0;j<3;j++){
            arr[i][j]=sc.nextInt();
        }
       }
       for(int i=0;i<3;i++){
        for(int j=0;j<3;j++){
            arr2[i][j]=sc.nextInt();
        }
       }
             
for(int i=0;i<3;i++){
        for(int j=0;j<3;j++){
            sum[i][j]=arr[i][j]+arr2[j][i];
        }
    }
    System.out.println("Sum of two matrices is:");
    for(int i=0;i<3;i++){
        for(int j=0;j<3;j++){
            System.out.print(sum[i][j]+" ");
        }
        System.out.println();
    }
    }
}
