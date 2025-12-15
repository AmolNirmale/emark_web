import React, { useEffect } from 'react';
import { Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './stock-details.reducer';

export const StockDetailsDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const stockDetailsEntity = useAppSelector(state => state.myapp.stockDetails.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="stockDetailsDetailsHeading">
          <Translate contentKey="myApp.emarketStockDetails.detail.title">StockDetails</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{stockDetailsEntity.id}</dd>
          <dt>
            <span id="stockId">
              <Translate contentKey="myApp.emarketStockDetails.stockId">Stock Id</Translate>
            </span>
          </dt>
          <dd>{stockDetailsEntity.stockId}</dd>
          <dt>
            <span id="stockAvailable">
              <Translate contentKey="myApp.emarketStockDetails.stockAvailable">Stock Available</Translate>
            </span>
          </dt>
          <dd>{stockDetailsEntity.stockAvailable ? 'true' : 'false'}</dd>
          <dt>
            <span id="quanity">
              <Translate contentKey="myApp.emarketStockDetails.quanity">Quanity</Translate>
            </span>
          </dt>
          <dd>{stockDetailsEntity.quanity}</dd>
          <dt>
            <span id="color">
              <Translate contentKey="myApp.emarketStockDetails.color">Color</Translate>
            </span>
          </dt>
          <dd>{stockDetailsEntity.color}</dd>
          <dt>
            <span id="cashonly">
              <Translate contentKey="myApp.emarketStockDetails.cashonly">Cashonly</Translate>
            </span>
          </dt>
          <dd>{stockDetailsEntity.cashonly}</dd>
          <dt>
            <Translate contentKey="myApp.emarketStockDetails.productDetails">Product Details</Translate>
          </dt>
          <dd>{stockDetailsEntity.productDetails ? stockDetailsEntity.productDetails.id : ''}</dd>
        </dl>
        <Button tag={Link} to="/stock-details" replace color="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button tag={Link} to={`/stock-details/${stockDetailsEntity.id}/edit`} replace color="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default StockDetailsDetail;
