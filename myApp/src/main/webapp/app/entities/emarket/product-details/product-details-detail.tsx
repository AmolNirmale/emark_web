import React, { useEffect } from 'react';
import { Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './product-details.reducer';

export const ProductDetailsDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const productDetailsEntity = useAppSelector(state => state.myapp.productDetails.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="productDetailsDetailsHeading">
          <Translate contentKey="myApp.emarketProductDetails.detail.title">ProductDetails</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="myApp.emarketProductDetails.id">Id</Translate>
            </span>
          </dt>
          <dd>{productDetailsEntity.id}</dd>
          <dt>
            <span id="productDescription">
              <Translate contentKey="myApp.emarketProductDetails.productDescription">Product Description</Translate>
            </span>
          </dt>
          <dd>{productDetailsEntity.productDescription}</dd>
          <dt>
            <span id="productName">
              <Translate contentKey="myApp.emarketProductDetails.productName">Product Name</Translate>
            </span>
          </dt>
          <dd>{productDetailsEntity.productName}</dd>
          <dt>
            <span id="productCategory">
              <Translate contentKey="myApp.emarketProductDetails.productCategory">Product Category</Translate>
            </span>
          </dt>
          <dd>{productDetailsEntity.productCategory}</dd>
          <dt>
            <span id="pictureAvailable">
              <Translate contentKey="myApp.emarketProductDetails.pictureAvailable">Picture Available</Translate>
            </span>
          </dt>
          <dd>{productDetailsEntity.pictureAvailable ? 'true' : 'false'}</dd>
          <dt>
            <span id="productPrice">
              <Translate contentKey="myApp.emarketProductDetails.productPrice">Product Price</Translate>
            </span>
          </dt>
          <dd>{productDetailsEntity.productPrice}</dd>
          <dt>
            <span id="productImage">
              <Translate contentKey="myApp.emarketProductDetails.productImage">Product Image</Translate>
            </span>
          </dt>
          <dd>{productDetailsEntity.productImage}</dd>
          <dt>
            <span id="stockId">
              <Translate contentKey="myApp.emarketProductDetails.stockId">Stock Id</Translate>
            </span>
          </dt>
          <dd>{productDetailsEntity.stockId}</dd>
        </dl>
        <Button tag={Link} to="/product-details" replace color="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button tag={Link} to={`/product-details/${productDetailsEntity.id}/edit`} replace color="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default ProductDetailsDetail;
