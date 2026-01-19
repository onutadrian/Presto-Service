package ro.newtab.menteno.core.dto.request;

import lombok.Data;

import java.awt.image.BufferedImage;

@Data
public class RoomRequest {
    private Integer number;
    private BufferedImage qr;
    private BufferedImage logo;
}
