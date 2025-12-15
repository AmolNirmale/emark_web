import React from 'react';

import { ReducersMapObject, combineReducers } from '@reduxjs/toolkit';
import { Route } from 'react-router';

import getStore from 'app/config/store';
import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import ProductDetails from './emarket/product-details';
import StockDetails from './emarket/stock-details';
import entitiesReducers from './reducers';
/* jhipster-needle-add-route-import - JHipster will add routes here */

export default () => {
  const store = getStore();
  store.injectReducer('myapp', combineReducers(entitiesReducers as ReducersMapObject));
  return (
    <div>
      <ErrorBoundaryRoutes>
        {/* prettier-ignore */}
        <Route path="/product-details/*" element={<ProductDetails />} />
        <Route path="/stock-details/*" element={<StockDetails />} />
        {/* jhipster-needle-add-route-path - JHipster will add routes here */}
      </ErrorBoundaryRoutes>
    </div>
  );
};
