package com.nexo_chain.modules.box_lots.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class BoxLotId implements Serializable {

    @Column(name = "box_id", nullable = false)
    private UUID boxId;

    @Column(name = "lot_id", nullable = false)
    private UUID lotId;
}
