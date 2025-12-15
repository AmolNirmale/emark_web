import React from 'react';
import { Translate } from 'react-jhipster';

import MenuItem from 'app/shared/layout/menus/menu-item';

const EntitiesMenu = () => {
  return (
    <>
      {/* prettier-ignore */}
      <MenuItem icon="asterisk" to="/product-details">
        <Translate contentKey="global.menu.entities.emarketProductDetails" />
      </MenuItem>
      <MenuItem icon="asterisk" to="/stock-details">
        <Translate contentKey="global.menu.entities.emarketStockDetails" />
      </MenuItem>
      {/* jhipster-needle-add-entity-to-menu - JHipster will add entities to the menu here */}
    </>
  );
};

export default EntitiesMenu;
