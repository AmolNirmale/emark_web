import React, { useEffect, useState } from 'react';
import { Translate, getSortState } from 'react-jhipster';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { Button, Table } from 'reactstrap';

import { faSort, faSortDown, faSortUp } from '@fortawesome/free-solid-svg-icons';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { overrideSortStateWithQueryParams } from 'app/shared/util/entity-utils';
import { ASC, DESC } from 'app/shared/util/pagination.constants';

import { getEntities } from './product-details.reducer';

export const ProductDetails = () => {
  const dispatch = useAppDispatch();

  const pageLocation = useLocation();
  const navigate = useNavigate();

  const [sortState, setSortState] = useState(overrideSortStateWithQueryParams(getSortState(pageLocation, 'id'), pageLocation.search));

  const productDetailsList = useAppSelector(state => state.myapp.productDetails.entities);
  const loading = useAppSelector(state => state.myapp.productDetails.loading);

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
      <h2 id="product-details-heading" data-cy="ProductDetailsHeading">
        <Translate contentKey="myApp.emarketProductDetails.home.title">Product Details</Translate>
        <div className="d-flex justify-content-end">
          <Button className="me-2" color="info" onClick={handleSyncList} disabled={loading}>
            <FontAwesomeIcon icon="sync" spin={loading} />{' '}
            <Translate contentKey="myApp.emarketProductDetails.home.refreshListLabel">Refresh List</Translate>
          </Button>
          <Link to="/product-details/new" className="btn btn-primary jh-create-entity" id="jh-create-entity" data-cy="entityCreateButton">
            <FontAwesomeIcon icon="plus" />
            &nbsp;
            <Translate contentKey="myApp.emarketProductDetails.home.createLabel">Create new Product Details</Translate>
          </Link>
        </div>
      </h2>
      <div className="table-responsive">
        {productDetailsList?.length > 0 ? (
          <Table responsive>
            <thead>
              <tr>
                <th className="hand" onClick={sort('id')}>
                  <Translate contentKey="myApp.emarketProductDetails.id">Id</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('id')} />
                </th>
                <th className="hand" onClick={sort('productDescription')}>
                  <Translate contentKey="myApp.emarketProductDetails.productDescription">Product Description</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('productDescription')} />
                </th>
                <th className="hand" onClick={sort('productName')}>
                  <Translate contentKey="myApp.emarketProductDetails.productName">Product Name</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('productName')} />
                </th>
                <th className="hand" onClick={sort('productCategory')}>
                  <Translate contentKey="myApp.emarketProductDetails.productCategory">Product Category</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('productCategory')} />
                </th>
                <th className="hand" onClick={sort('pictureAvailable')}>
                  <Translate contentKey="myApp.emarketProductDetails.pictureAvailable">Picture Available</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('pictureAvailable')} />
                </th>
                <th className="hand" onClick={sort('productPrice')}>
                  <Translate contentKey="myApp.emarketProductDetails.productPrice">Product Price</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('productPrice')} />
                </th>
                <th className="hand" onClick={sort('productImage')}>
                  <Translate contentKey="myApp.emarketProductDetails.productImage">Product Image</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('productImage')} />
                </th>
                <th className="hand" onClick={sort('stockId')}>
                  <Translate contentKey="myApp.emarketProductDetails.stockId">Stock Id</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('stockId')} />
                </th>
                <th />
              </tr>
            </thead>
            <tbody>
              {productDetailsList.map(productDetails => (
                <tr key={`entity-${productDetails.id}`} data-cy="entityTable">
                  <td>
                    <Button tag={Link} to={`/product-details/${productDetails.id}`} color="link" size="sm">
                      {productDetails.id}
                    </Button>
                  </td>
                  <td>{productDetails.productDescription}</td>
                  <td>{productDetails.productName}</td>
                  <td>{productDetails.productCategory}</td>
                  <td>{productDetails.pictureAvailable ? 'true' : 'false'}</td>
                  <td>{productDetails.productPrice}</td>
                  <td>{productDetails.productImage}</td>
                  <td>{productDetails.stockId}</td>
                  <td className="text-end">
                    <div className="btn-group flex-btn-group-container">
                      <Button tag={Link} to={`/product-details/${productDetails.id}`} color="info" size="sm" data-cy="entityDetailsButton">
                        <FontAwesomeIcon icon="eye" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.view">View</Translate>
                        </span>
                      </Button>
                      <Button
                        tag={Link}
                        to={`/product-details/${productDetails.id}/edit`}
                        color="primary"
                        size="sm"
                        data-cy="entityEditButton"
                      >
                        <FontAwesomeIcon icon="pencil-alt" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.edit">Edit</Translate>
                        </span>
                      </Button>
                      <Button
                        onClick={() => (window.location.href = `/product-details/${productDetails.id}/delete`)}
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
              <Translate contentKey="myApp.emarketProductDetails.home.notFound">No Product Details found</Translate>
            </div>
          )
        )}
      </div>
    </div>
  );
};

export default ProductDetails;
