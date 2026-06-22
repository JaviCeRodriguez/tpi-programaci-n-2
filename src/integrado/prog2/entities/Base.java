/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package integrado.prog2.entities;

import java.time.LocalDateTime;

/**
 *
 * @author javic
 */
public abstract class Base {
    private static long idCounter = 1;
    private Long id;
    private boolean eliminado;
    private LocalDateTime createdAt;
    
    public Base() {
        this.id = idCounter;
        idCounter++;
        this.eliminado = false;
        this.createdAt = LocalDateTime.now();
    }
    
    public Base(Long id) {
        if (id == null) {
            this.id = idCounter;
            idCounter++;
        } else {
            this.id = id;
        }
        
        this.eliminado = false;
        this.createdAt = LocalDateTime.now();
        
        if (id != null && id >= idCounter) {
            idCounter = id + 1;
        }
    }
    
    public Long getId() {
        return id;
    }
    
    public boolean isEliminado() {
        return eliminado;
    }
    
    public void setEliminado(boolean eliminado) {
        this.eliminado = eliminado;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Base otraEntidad = (Base) obj;
        return id != null && id.equals(otraEntidad.id);
    }
    
    @Override
    public int hashCode() {
        if (id == null) {
            return 0;
        }
        return id.hashCode();
    }
}
