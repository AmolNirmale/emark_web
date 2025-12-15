import React, { useEffect, useState } from 'react';
import { Translate, getSortState } from 'react-jhipster';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { Button, Table } from 'reactstrap';

import { faSort, faSortDown, faSortUp } from '@fortawesome/free-solid-svg-icons';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { overrideSortStateWithQueryParams } from 'app/shared/util/entity-utils';
import { ASC, DESC } from 'app/shared/util/pagination.constants';

import { getEntities } from './stock-details.reducer';

export const StockDetails = () => {
  const dispatch = useAppDispatch();

  const pageLocation = useLocation();
  const navigate = useNavigate();

  const [sortState, setSortState] = useState(overrideSortStateWithQueryParams(getSortState(pageLocation, 'id'), pageLocation.search));

  const stockDetailsList = useAppSelector(state => state.myapp.stockDetails.entities);
  const loading = useAppSelector(state => state.myapp.stockDetails.loading);

  const getAllEntities = () => {
    dispatch(
      getEntities({
        sort: `${sortState.sort},${sortState.order}`,
      }),
    );
  };

  const sortEntities = () => {
    getAllEntities();
    const endURL = `?sort=${sortState.sort},${sortState.order}`;
    if (pageLocation.search !== endURL) {
      navigate(`${pageLocation.pathname}${endURL}`);
    }
  };

  useEffect(() => {
    sortEntities();
  }, [sortState.order, sortState.sort]);

  const sort = p => () => {
    setSortState({
      ...sortState,
      order: sortState.order === ASC ? DESC : ASC,
      sort: p,
    });
  };

  const handleSyncList = () => {
    sortEntities();
  };

  const getSortIconByFieldName = (fieldName: string) => {
    const sortFieldName = sortState.sort;
    const order = sortState.order;
    if (sortFieldName !== fieldName) {
      return faSort;
    }
    return order === ASC ? faSortUp : faSortDown;
  };

  return (
    <div>
      <h2 id="stock-details-heading" data-cy="StockDetailsHeading">
        <Translate contentKey="myApp.emarketStockDetails.home.title">Stock Details</Translate>
        <div className="d-flex justify-content-end">
          <Button className="me-2" color="info" onClick={handleSyncList} disabled={loading}>
            <FontAwesomeIcon icon="sync" spin={loading} />{' '}
            <Translate contentKey="myApp.emarketStockDetails.home.refreshListLabel">Refresh List</Translate>
          </Button>
          <Link to="/stock-details/new" className="btn btn-primary jh-create-entity" id="jh-create-entity" data-cy="entityCreateButton">
            <FontAwesomeIcon icon="plus" />
            &nbsp;
            <Translate contentKey="myApp.emarketStockDetails.home.createLabel">Create new Stock Details</Translate>
          </Link>
        </div>
      </h2>
      <div className="table-responsive">
        {stockDetailsList?.length > 0 ? (
          <Table responsive>
            <thead>
              <tr>
                <th className="hand" onClick={sort('id')}>
                  <Translate contentKey="myApp.emarketStockDetails.id">ID</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('id')} />
                </th>
                <th className="hand" onClick={sort('stockId')}>
                  <Translate contentKey="myApp.emarketStockDetails.stockId">Stock Id</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('stockId')} />
                </th>
                <th className="hand" onClick={sort('stockAvailable')}>
                  <Translate contentKey="myApp.emarketStockDetails.stockAvailable">Stock Available</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('stockAvailable')} />
                </th>
                <th className="hand" onClick={sort('quanity')}>
                  <Translate contentKey="myApp.emarketStockDetails.quanity">Quanity</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('quanity')} />
                </th>
                <th className="hand" onClick={sort('color')}>
                  <Translate contentKey="myApp.emarketStockDetails.color">Color</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('color')} />
                </th>
                <th className="hand" onClick={sort('cashonly')}>
                  <Translate contentKey="myApp.emarketStockDetails.cashonly">Cashonly</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('cashonly')} />
                </th>
                <th>
                  <Translate contentKey="myApp.emarketStockDetails.productDetails">Product Details</Translate>{' '}
                  <FontAwesomeIcon icon="sort" />
                </th>
                <th />
              </tr>
            </thead>
            <tbody>
              {stockDetailsList.map(stockDetails => (
                <tr key={`entity-${stockDetails.id}`} data-cy="entityTable">
                  <td>
                    <Button tag={Link} to={`/stock-details/${stockDetails.id}`} color="link" size="sm">
                      {stockDetails.id}
                    </Button>
                  </td>
                  <td>{stockDetails.stockId}</td>
                  <td>{stockDetails.stockAvailable ? 'true' : 'false'}</td>
                  <td>{stockDetails.quanity}</td>
                  <td>{stockDetails.color}</td>
                  <td>{stockDetails.cashonly}</td>
                  <td>
                    {stockDetails.productDetails ? (
                      <Link to={`/product-details/${stockDetails.productDetails.id}`}>{stockDetails.productDetails.id}</Link>
                    ) : (
                      ''
                    )}
                  </td>
                  <td className="text-end">
                    <div className="btn-group flex-btn-group-container">
                      <Button tag={Link} to={`/stock-details/${stockDetails.id}`} color="info" size="sm" data-cy="entityDetailsButton">
                        <FontAwesomeIcon icon="eye" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.view">View</Translate>
                        </span>
                      </Button>
                      <Button tag={Link} to={`/stock-details/${stockDetails.id}/edit`} color="primary" size="sm" data-cy="entityEditButton">
                        <FontAwesomeIcon icon="pencil-alt" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.edit">Edit</Translate>
                        </span>
                      </Button>
                      <Button
                        onClick={() => (window.location.href = `/stock-details/${stockDetails.id}/delete`)}
                        color="danger"
                        size="sm"
                        data-cy="entityDeleteButton"
                      >
                        <FontAwesomeIcon icon="trash" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.delete">Delete</Translate>
                        </span>
                      </Button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </Table>
        ) : (
          !loading && (
            <div className="alert alert-warning">
              <Translate contentKey="myApp.emarketStockDetails.home.notFound">No Stock Details found</Translate>
            </div>
          )
        )}
      </div>
    </div>
  );
};

export default StockDetails;
