package Beans;

import java.io.Serializable;
import java.util.*;

import javax.persistence.*;
@Entity
@PrimaryKeyJoinColumn(name = "homme_id")
public class Homme extends Personne {
    
    // Relation One-to-Many vers Mariage (époux)
    @OneToMany(mappedBy = "homme", fetch = FetchType.LAZY)
    private List<Mariage> mariages;

	public Homme(String string, String string2, Date date) {
		// TODO Auto-generated constructor stub
	}

	public List<Mariage> getMariages() {
		return mariages;
	}

	public void setMariages(List<Mariage> mariages) {
		this.mariages = mariages;
	}
    
    
    
}