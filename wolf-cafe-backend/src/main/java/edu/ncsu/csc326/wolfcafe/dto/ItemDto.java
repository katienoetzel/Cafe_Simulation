package edu.ncsu.csc326.wolfcafe.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Item for data transfer.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ItemDto {
    private Long id;
    private String name;
    private String description;
    private double price;
	public Object getName() {
		// TODO Auto-generated method stub
		return null;
	}
	public Object getDescription() {
		// TODO Auto-generated method stub
		return null;
	}
	public Object getPrice() {
		// TODO Auto-generated method stub
		return null;
	}
	public void setName(String itemName) {
		// TODO Auto-generated method stub
		
	}
	public void setDescription(String itemDescription) {
		// TODO Auto-generated method stub
		
	}
	public void setPrice(double itemPrice) {
		// TODO Auto-generated method stub
		
	}
	public void setId(long l) {
		// TODO Auto-generated method stub
		
	}
}
