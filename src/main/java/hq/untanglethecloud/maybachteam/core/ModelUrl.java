package hq.untanglethecloud.maybachteam.core;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

@Data
@Builder
public class ModelUrl implements Serializable {
    String url;
}
