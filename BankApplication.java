package Bank;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.*;

public class BankApplication {
	static Scanner sc = new Scanner(System.in);
	
	public static void main(String args[]) throws NotValidException, SQLException, ClassNotFoundException {
		Class.forName("com.mysql.cj.jdbc.Driver");
		String url = "jdbc:mysql://localhost:3306/bank_application";
		String username = "root";
		String pass = "";
		Connection con = DriverManager.getConnection(url, username, pass);
		Statement st = con.createStatement();
		boolean co = true;
		System.out.println("--------Welcome to the Bank App--------");
		do {
			System.out.println();
			System.out.println("1 : Create new Account.");
			System.out.println("2 : Deposit Money.");
			System.out.println("3 : Withdraw money.");
			System.out.println("4 : Check Balance.");
			System.out.println("5 : Delete Account.");
			System.out.println("6 : Exit.");
			System.out.print("Enter your Choice : ");
			byte ch = sc.nextByte();
			switch(ch) {
				case 1 : registration();
					break;
				case 2 : deposit(con);
					break;
				case 3 : withdraw(con);
					break;
				case 4 : checkBalance(st);
					break;
				case 5 : deleteAcount(st);
					break;
				case 6 : co=false;
					break;
				default : System.out.println("Invalid Choice");
			}
		}while(co);
		System.out.println("Thank you! Visit Again!");
	}
	
	static void registration() throws NotValidException{
		boolean isValid = true;
		System.out.println("_________New Registration____________");
		String Name = null;
        boolean isNameValid = false;
        sc.nextLine();
       
        while (!isNameValid) {
        	 System.out.print("Enter your Name: ");
            Name = sc.nextLine();
            
            if (Name.isEmpty()) {
                System.out.println("Name cannot be empty. Try again.");
            } 
            else if (!Name.matches("^[A-Za-z ]+$")) {
                System.out.println("Name should contain only alphabets and spaces. Please try again.");
            } 
            else {
                System.out.println("Hello, " + Name + "!");
                isNameValid = true;   
            }
        }

         
        long Adhar = 0;
        boolean isAdharValid = false;

        do {
            System.out.print("Enter your Aadhar number: ");

            try {
                Adhar = sc.nextLong();

               
                if (Adhar >= 100000000000L && Adhar <= 999999999999L) {
//                    System.out.println("Aadhar number is : " + Adhar);
                    isAdharValid = true;
                } else {
                    System.out.println("Invalid Aadhaar number! It must be exactly 12 digits and not start with 0.");
                }

            } catch (InputMismatchException e) {
                System.out.println("Invalid input! Please enter only numeric digits.");
                sc.nextLine(); 
            }

        } while (!isAdharValid);
        long Contact = 0;
        boolean isContactValid = false;

        do {
            System.out.print("Enter your contact number: ");

            try {
                Contact = sc.nextLong();

                
                if (Contact >= 6000000000L && Contact <= 9999999999L) {
//                    System.out.println("Contact : " + Contact);
                    isContactValid = true;
                } else {
                    System.out.println("Invalid ! It must be a 10 digit number starting from 6–9.");
                }

            } catch (InputMismatchException e) {
                System.out.println("Invalid input! Please enter only digits.");
                sc.nextLine();  
            }

        } while (!isContactValid);
		 
		  String Email;
	        boolean isEmailValid = false;

	        do {
	            System.out.print("Enter your Email ID: ");
	            Email = sc.next().trim();
	            String emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

	            if (Email.matches(emailRegex)) {
//	                System.out.println("Email ID: " + Email);
	                isEmailValid = true;
	            } else {
	                System.out.println("Invalid Email ! Example: example@gmail.com");
	            }

	        } while (!isEmailValid);
		
	        boolean isAddressValid = false;
	        String Address;

	        do {
	            System.out.print("Enter your Address: ");
	            Address = sc.next();  

	             
	            String addressRegex = "^[A-Za-z0-9\\s,./-]{5,100}$";

	            if (Address.isEmpty()) {
	                System.out.println("Address cannot be empty.");
	            } 
	            else if (Address.matches(addressRegex)) {
//	                System.out.println("Valid Address: " + Address);
	                isAddressValid = true;
	            } 
	            else {
	                System.out.println("Invalid Address! Use only letters, numbers, spaces, and , . / -");
	            }

	        } while (!isAddressValid);
	        
	        int Pin = 0;
	        boolean isPinValid = false;

	        do {
	            System.out.print("Create a 4-digit PIN: ");

	            try {
	                Pin = sc.nextInt();

	                 if (Pin >= 1000 && Pin <= 9999) {
	                    isPinValid = true;
	                } else {
	                    System.out.println("Invalid PIN! It must be exactly 4 digits.");
	                }

	            } catch (InputMismatchException e) {
	                System.out.println("Invalid input! Please enter only digits.");
	                sc.nextLine();  
	            }

	        } while (!isPinValid);
		
	        double Amount = 0;
	        boolean isAmountValid = false;
	        do {
	            System.out.print("Enter Initial Deposit Amount: ");
	            try {
	                Amount = sc.nextDouble();

	                if (Amount > 0) {
	                    System.out.println("Account has been created successfully!");
	                    isAmountValid = true;
	                    Account ac = new Account(Name,Adhar,Contact,Email,Address,Pin,Amount);
	            		ac.getAcNo();
	                } 
	                else if (Amount == 0) {
	                    System.out.println("Amount can't be zero. Please enter a positive value.");
	                } 
	                else {
	                    System.out.println("Please enter a positive amount.");
	                }

	            } catch (InputMismatchException e) {
	                System.out.println("Invalid ! Please enter numeric value only.");
	                sc.next(); 
	            }

	        } while (!isAmountValid);
}
	
	static void deposit(Connection con) throws SQLException {
		System.out.println("\n-----Deposit Money------");
		Statement st = con.createStatement();
		ResultSet rs = st.executeQuery("select * from registered_users");
		System.out.print("Enter your Ac/No : ");
		long acc = sc.nextLong();
		int userPin = 0;
		double balance = 0.0;
		boolean isPresent = true;
		do {
			long temp=0;
			boolean isMatch = false;
			while(rs.next()) {
				temp = rs.getLong(1);
				if(temp == acc) {
					isMatch = true;
					userPin = rs.getInt(5);
					balance = rs.getDouble(6);
					break;
				}
			}
			if(isMatch) {
				isPresent = false;
			}else {
				try {
					throw new NotValidException("Invalid Account Number");
				}catch(Exception e) {
					System.out.println(e);
					System.out.print("Re-Enter Your Ac/No : ");
				}
			}
		}while(isPresent);
		System.out.print("Enter PIN : ");
		int Pin = 0;
		boolean CP = true;
		do {
			Pin = sc.nextInt();
			if(Pin == userPin) {
				CP=false;
			}else {
				try {
					throw new NotValidException("Incorrect PIN.");
				}catch(Exception e) {
					System.out.println(e);
					System.out.print("Re-Enter Correct PIN : ");
				}
			}
		}while(CP);
	 
		double Amount =0.0;
		boolean validAmount=false;
			do {
		        System.out.print("Enter Amount : ");
		        Amount = sc.nextDouble();

		        if (Amount > 0) {
		            validAmount = true;
		        } else {
		            try {
		                throw new NotValidException("Amount must be POSITIVE and greater than 0.");
		            } catch (Exception e) {
		                System.out.println(e);
		                System.out.println("Please enter a positive deposit amount.\n");
		            }
		        }
		    } while (!validAmount);
		
		PreparedStatement ps = con.prepareStatement("update registered_users set Amount=? where Id=?");
		ps.setDouble(1, balance+Amount);
		ps.setLong(2, acc);
		try {
			ps.executeUpdate();
			System.out.println("₹"+Amount+" is Credited in your acount");
		}catch(Exception e) {
			System.out.println(e);
		}
	}
	
	static void withdraw(Connection con) throws SQLException {
		System.out.println("\n-----Withdraw Money------");
		Statement st = con.createStatement();
		ResultSet rs = st.executeQuery("select * from registered_users");
		System.out.print("Enter your Ac/No : ");
		long ac = sc.nextLong();
		int userPin = 0;
		double Balance = 0.0;
		boolean isPresent = true;
		do {
			long temp=0;
			boolean isMatch = false;
			while(rs.next()) {
				temp = rs.getLong(1);
				if(temp == ac) {
					isMatch = true;
					userPin = rs.getInt(5);
					Balance = rs.getDouble(6);
					break;
				}
			}
			if(isMatch) {
				isPresent = false;
			}else {
				try {
					throw new NotValidException("Invalid Account Number");
				}catch(Exception e) {
					 System.out.print("Re-Enter Your Ac/No : ");
				}
			}
		}while(isPresent);
		System.out.print("Enter PIN : ");
		int Pin = 0;
		boolean CP = true;
		do {
			Pin = sc.nextInt();
			if(Pin == userPin) {
				CP=false;
			}else {
				try {
					throw new NotValidException("Incorrect PIN.");
				}catch(Exception e) {
					System.out.println(e);
					System.out.print("Re-Enter Correct PIN : ");
				}
			}
		}while(CP);
	    double Amount = 0.0;
	    boolean fundvalid = false;

	    do {
	        System.out.print("Enter Amount : ");
	        Amount = sc.nextDouble();

	        if (Amount <= 0) {
	            try {
	                throw new NotValidException("Amount must be a POSITIVE value.");
	            } catch (Exception e) {
	                System.out.println(e);
	                System.out.println("Enter a positive amount.\n");
	            }
	        } 
	        else if (Amount > Balance) {
	            try {
	                throw new InsufficientFundException("Insufficient Balance!");
	            } catch (Exception e) {
	                System.out.println(e);
	                System.out.println("Available Balance: ₹" + Balance);
	                System.out.println("Enter an amount less than your balance.\n");
	            }
	        }
	        else {
	            fundvalid = true;
	        }

	    } while (!fundvalid);
		PreparedStatement ps = con.prepareStatement("update registered_users set Amount=? where Id=?");
		ps.setDouble(1, Balance-Amount);
		ps.setLong(2, ac);
		try {
			ps.executeUpdate();
		}catch(Exception e) {
			System.out.println(e);
		}
		System.out.println("The amount ₹"+Amount+" withdrawed from your acount");
	}
	static void checkBalance(Statement st) throws SQLException {
		System.out.println("\n------Check Balance------");
		System.out.print("Enter your Account Number : ");
		long ac = 0;
		boolean acPresent = true;
		int userPin = 0;
		double Balance = 0.0;
		ResultSet rs = st.executeQuery("select * from registered_users"); 
		do {
			ac = sc.nextLong();
			while(rs.next()) {
				if(ac == rs.getLong(1)) {
					userPin = rs.getInt(5);
					Balance = rs.getDouble(6);
					acPresent = false;
					break;
				}
			}
			if(acPresent) {
				try {
					throw new NotValidException("Invalid Account Number.");
				}catch(Exception e) {
					System.out.println(e);
					System.out.print("Re-Enter Account Number : ");
				}
			}
		}while(acPresent);
		System.out.print("Enter your PIN : ");
		int Pin = 0;
		boolean pinCorrect = true;
		do {
			Pin = sc.nextInt();
			if(userPin == Pin) {
				pinCorrect =false;
			}else {
				try {
					throw new NotValidException("Incorrect PIN.");
				}catch(Exception e) {
					 System.out.print("Re-Enter PIN : ");
				}
			}
		}while(pinCorrect);
		System.out.println("\nAvailable Balance is : "+Balance+"\n");
	}
	static void deleteAcount(Statement st) throws SQLException {
		System.out.println("\n------Delete Account------");
		System.out.print("Enter your Account Number : ");
		long ac = 0;
		boolean acPresent = true;
		int userPin = 0;
		long userAdhar = 0;
		ResultSet rs = st.executeQuery("select * from registered_users"); 
		do {
			ac = sc.nextLong();
			while(rs.next()) {
				if(ac == rs.getLong(1)) {
					userPin = rs.getInt(5);
					userAdhar = rs.getLong(8);
					acPresent = false;
					break;
				}
			}
			if(acPresent) {
				try {
					throw new NotValidException("Invalid Account Number.");
				}catch(Exception e) {
					System.out.println(e);
					System.out.print("Re-Enter Account Number : ");
				}
			}
		}while(acPresent);
		System.out.print("Enter Your Linked Adhar : ");
		long Adhar =0 ;
		boolean validAdhar = true;
		do {
			Adhar = sc.nextLong();
			if(Adhar == userAdhar) {
				validAdhar = false;
			}else {
				try {
					throw new NotValidException("Incorrect Adhar Number");
				}catch(Exception e) {
					 System.out.print("Re-Enter Your Adhar : ");
				}
			}
		}while(validAdhar);
		System.out.print("Enter your PIN : ");
		int Pin = 0;
		boolean pinCorrect = true;
		do {
			Pin = sc.nextInt();
			if(userPin == Pin) {
				pinCorrect =false;
			}else {
				try {
					throw new NotValidException("Incorrect PIN.");
				}catch(Exception e) {
					 System.out.print("Re-Enter PIN : ");
				}
			}
		}while(pinCorrect);
		try {
			Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/bank_application", "root", "");
			PreparedStatement ps = con.prepareStatement("delete from registered_users where Id=?");
			ps.setLong(1, ac);
			ps.executeUpdate();
		}catch(Exception e) {
			System.out.println(e);
		}
		System.out.println("Your account has been Deleted!");
	}
	
}

class Account{
	private long Id;
	private int Pin;
	private long Adhar;
	private String Name;
	private String Email;
	private long Contact;
	private String Address;
	private double Balance;
	Account(String Name,long Adhar,long Contact,String Email,String Address,int Pin,double Balance){
		this.Name=Name;
		this.Adhar = Adhar;
		this.Contact=Contact;
		this.Email = Email;
		this.Address=Address;
		this.Pin = Pin;
		this.Balance = Balance;
		dataStoreToDb();
	}
	void getAcNo() {
		try {
			Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/bank_application", "root", "");
			Statement st = con.createStatement();
			ResultSet rs = st.executeQuery("SELECT * FROM registered_users");
			while(rs.next()) {
				if(rs.getLong(8) == Adhar) {
					System.out.println("Your Account Number is : "+rs.getLong(1));
				}
			}
		}catch(Exception e) {
			 
		}
	}
	void dataStoreToDb() {
		try {
			Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/bank_application", "root", "");
			Statement st = con.createStatement();
			ResultSet rs = st.executeQuery("select * from registered_users");
			int c = 0;
			long prevAcNum=0;
			while(rs.next()) {
				c++;
				prevAcNum = rs.getLong(1);
			}
			if(c!=0) {
				Id = prevAcNum+1l;
			}else {
				Id = 10000000000l;
			}
			
			PreparedStatement ps = con.prepareStatement("insert into registered_users(Id,Name,Email,Address,Pin,Amount,Contact,Adhar) values(?,?,?,?,?,?,?,?)");
			ps.setLong(1, Id+c);
			ps.setString(2, Name);
			ps.setString(3, Email);
			ps.setString(4, Address);
			ps.setInt(5, Pin);
			ps.setDouble(6, Balance);
			ps.setLong(7, Contact);
			ps.setLong(8, Adhar);
			 
			try {
				ps.executeUpdate();
			}catch(Exception e) {
				System.out.println(e);
			}
			
		}catch(Exception e) {
			System.out.println(e);
		}
		 
	}

}
class NotValidException extends Exception{
	public NotValidException(String msg){
		super(msg);
	}
}
class InsufficientFundException extends Exception{
	InsufficientFundException(String msg){
		super(msg);
	}
}
