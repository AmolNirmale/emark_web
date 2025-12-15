import React from 'react';

import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import StockDetails from './stock-details';
import StockDetailsDeleteDialog from './stock-details-delete-dialog';
import StockDetailsDetail from './stock-details-detail';
import StockDetailsUpdate from './stock-details-update';

const StockDetailsRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<StockDetails />} />
    <Route path="new" element={<StockDetailsUpdate />} />
    <Route path=":id">
      <Route index element={<StockDetailsDetail />} />
      <Route path="edit" element={<StockDetailsUpdate />} />
      <Route path="delete" element={<StockDetailsDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default StockDetailsRoutes;
