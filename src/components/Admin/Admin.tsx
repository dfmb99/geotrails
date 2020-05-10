import React, {FC, useEffect, useState} from 'react';
import {connect} from "react-redux";
import {dispatchToProps, stateToProps, StoreProps} from "../../store/appStore";
import {RouteComponentProps, withRouter} from "react-router";
import './Admin.css'
import { Nav, Button, Tab, Col, Row } from 'react-bootstrap';
import AllUsers from "./AllUsers/AllUsers";
import AllLogs from "./AllLogs/AllLogs";

interface IProps extends  RouteComponentProps<any>, StoreProps {
}


const Admin: FC<IProps> = (props) => {





    return (
    <div className='admin-wrapper'>
      Admin
            <div className='admin-buttons-wrapper' >

                <Tab.Container id="left-tabs-example" defaultActiveKey="first">
                    <Row>
                        <Col sm={4}>
                            <Nav variant="pills" className="flex-column">
                                <Nav.Item>
                                    <Nav.Link eventKey="first">Lista de Utilizadores</Nav.Link>
                                </Nav.Item>
                                <Nav.Item>
                                    <Nav.Link eventKey="second">Histórico de Logs</Nav.Link>
                                </Nav.Item>
                                <Nav.Item>
                                    <Nav.Link eventKey="third">Alterar dados de Utilizador</Nav.Link>
                                </Nav.Item>
                                <Nav.Item>
                                    <Nav.Link eventKey="fourth">Apagar Utilizador</Nav.Link>
                                </Nav.Item>
                            </Nav>
                        </Col>
                        <Col sm={8}>
                            <Tab.Content>
                                <Tab.Pane eventKey="first">
                                    <AllUsers/>
                                </Tab.Pane>
                                <Tab.Pane eventKey="second">
                                    <AllLogs />
                                </Tab.Pane>
                                <Tab.Pane eventKey="third">
                                    <div>
                                    <Button>Update User</Button>
                                    <Button>Update Password</Button>
                                    <Button>Update Email</Button>
                                    </div>
                                </Tab.Pane>
                                <Tab.Pane eventKey="fourth">
                                    <div>deleteUser</div>
                                </Tab.Pane>
                            </Tab.Content>
                        </Col>
                    </Row>
                </Tab.Container>

        </div>
    </div>
  );
}



export default connect(stateToProps, dispatchToProps)(withRouter(Admin));
