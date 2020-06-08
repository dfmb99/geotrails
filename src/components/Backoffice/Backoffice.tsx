import React, {FC, useEffect, useState} from 'react';
import {connect} from "react-redux";
import {dispatchToProps, stateToProps, StoreProps} from "../../store/appStore";
import {RouteComponentProps, withRouter} from "react-router";
import "./Backoffice.css"
import {getUser} from "../../http/http";
import {Button} from "@material-ui/core";


interface IProps extends RouteComponentProps<any>, StoreProps {

}


const Backoffice : FC<IProps> = (props) => {

    const [role, setRole] = useState(0)

    useEffect(() => {
        if (props.token !== '')
            getUser(props.token, props.user, props.idiom.idiom).then(
                response => {
                    setRole(response.data.role)
                },
                err => {

                }
            )
    }, [props.token, props.user])

    return (
    <div className="backoffice-wrapper">
        <h4 className="backoffice-header">Bem-vindo à Gestão de Sistema</h4>

        <div className="action-buttons-wrapper">
             <Button className="action-button" >Adicionar Questão</Button>
             <Button className="action-button" >Criar Quizz</Button>
             <Button className="action-button" >Criar Quizz</Button>
        </div>
    </div>
  );
}

export default connect(stateToProps, dispatchToProps)(withRouter(Backoffice));
