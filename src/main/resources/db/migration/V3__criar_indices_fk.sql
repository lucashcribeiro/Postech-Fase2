CREATE INDEX idx_restaurante_dono_usuario_id ON restaurante (dono_usuario_id);
CREATE INDEX idx_item_cardapio_restaurante_id ON item_cardapio (restaurante_id);
CREATE INDEX idx_usuario_tipo_usuario_tipo_usuario_id ON usuario_tipo_usuario (tipo_usuario_id);
