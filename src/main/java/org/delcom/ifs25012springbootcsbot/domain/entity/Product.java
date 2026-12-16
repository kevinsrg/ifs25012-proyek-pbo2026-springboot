package org.delcom.ifs25012springbootcsbot.domain.entity;

public record Product(Integer id, String name, String category, long price, int stock,
                      String description, String imagePath) {
}
