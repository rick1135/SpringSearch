package com.rick1135.SpringSearch.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Vaga {
    @Id
    private String id;
    private String titulo;
    private String empresa;
    private String link;
    private LocalDateTime dataEncontrada;
}
