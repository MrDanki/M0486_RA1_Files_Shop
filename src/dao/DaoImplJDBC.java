package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;

import model.Amount;
import model.Employee;
import model.Product;

public class DaoImplJDBC implements Dao {
	Connection connection;

	@Override
	public void connect() {
		// Define connection parameters
		String url = "jdbc:mysql://localhost:3306/shop";
		String user = "root";
		String pass = "";
		try {
			this.connection = DriverManager.getConnection(url, user, pass);
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	@Override
	public void disconnect() {
		// TODO Auto-generated method stub
		if (connection != null) {
			try {
				connection.close();
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		
	} 

	@Override
	public Employee getEmployee(int employeeId, String password) {
		Employee employee = null;
		String query = "select * from employee where employeeId= ? and password = ? ";
		
		try (PreparedStatement ps = connection.prepareStatement(query)) { 
    		ps.setInt(1,employeeId);
    	  	ps.setString(2,password);
    	  	//System.out.println(ps.toString());
            try (ResultSet rs = ps.executeQuery()) {
            	if (rs.next()) {
            		employee = new Employee(rs.getInt(1), rs.getString(2), rs.getString(3));
            	}
            }
        } catch (SQLException e) {
			// in case error in SQL
			e.printStackTrace();
		}
    	return employee;
	}

	/**
	 * Reads all the products from table inventory
	 * @return list of products, empty if there is any problem
	 */
	@Override
	public ArrayList<Product> getInventory() {
		ArrayList<Product> inventory = new ArrayList<>();
		String query = "SELECT id, name, wholesalerPrice, available, stock FROM inventory";

		try (PreparedStatement ps = connection.prepareStatement(query);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				Product product = new Product(
						rs.getString("name"),
						new Amount(rs.getDouble("wholesalerPrice")),
						rs.getBoolean("available"),
						rs.getInt("stock"));
				// keep the same id as in the database
				product.setId(rs.getInt("id"));
				inventory.add(product);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return inventory;
	}

	/**
	 * Inserts the current inventory in table historical_inventory.
	 * All the rows of one export share the same created_at.
	 * @return true if everything was saved, false if there was any problem
	 */
	@Override
	public boolean writeInventory(ArrayList<Product> inventory) {
		if (connection == null) {
			return false;
		}
		String query = "INSERT INTO historical_inventory "
				+ "(id_product, name, wholesalerPrice, available, stock, created_at) "
				+ "VALUES (?, ?, ?, ?, ?, ?)";
		Timestamp now = new Timestamp(System.currentTimeMillis());

		try (PreparedStatement ps = connection.prepareStatement(query)) {
			// all or nothing
			connection.setAutoCommit(false);

			for (Product product : inventory) {
				ps.setInt(1, product.getId());
				ps.setString(2, product.getName());
				ps.setDouble(3, product.getWholesalerPrice().getValue());
				ps.setBoolean(4, product.isAvailable());
				ps.setInt(5, product.getStock());
				ps.setTimestamp(6, now);
				ps.executeUpdate();
			}
			connection.commit();
			connection.setAutoCommit(true);
			return true;

		} catch (SQLException e) {
			e.printStackTrace();
			try {
				connection.rollback();
				connection.setAutoCommit(true);
			} catch (SQLException e1) {
				e1.printStackTrace();
			}
			return false;
		}
	}

	/**
	 * Inserts a new product in table inventory and sets in the product the id generated
	 */
	@Override
	public void addProduct(Product product) {
		String query = "INSERT INTO inventory (name, wholesalerPrice, available, stock) VALUES (?, ?, ?, ?)";

		try (PreparedStatement ps = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, product.getName());
			ps.setDouble(2, product.getWholesalerPrice().getValue());
			ps.setBoolean(3, product.isAvailable());
			ps.setInt(4, product.getStock());
			ps.executeUpdate();

			try (ResultSet keys = ps.getGeneratedKeys()) {
				if (keys.next()) {
					product.setId(keys.getInt(1));
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Updates the product in table inventory, found by its id
	 */
	@Override
	public void updateProduct(Product product) {
		String query = "UPDATE inventory SET name = ?, wholesalerPrice = ?, available = ?, stock = ? WHERE id = ?";

		try (PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setString(1, product.getName());
			ps.setDouble(2, product.getWholesalerPrice().getValue());
			ps.setBoolean(3, product.isAvailable());
			ps.setInt(4, product.getStock());
			ps.setInt(5, product.getId());
			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Deletes the product with this id from table inventory
	 */
	@Override
	public void deleteProduct(int productId) {
		String query = "DELETE FROM inventory WHERE id = ?";

		try (PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setInt(1, productId);
			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

}