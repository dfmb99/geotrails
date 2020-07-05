import React, {FC, useRef, useState} from 'react';
import {RouteComponentProps, withRouter} from "react-router";
import {dispatchToProps, stateToProps, StoreProps} from "../../../store/appStore";
import {connect} from "react-redux";
import {Notification} from "../../../http/httpTypes"
import './Notifications.css'

interface IProps extends RouteComponentProps<any>, StoreProps {
}

const Notifications: FC<IProps> = (props) => {

    const [notifs, setNotifs] = useState<Notification[]>([
        {id: 1, eventTime: 126453, owner: 'Gonçalo Condeço', type: 1},
        {id: 3, eventTime: 79864531, owner: 'Gonçalo Condeço', type: 1},
        {id: 8, eventTime: 126453, owner: 'Gonçalo Condeço', type: 2},
        {id: 15, eventTime: 645136485, owner: 'Gonçalo Condeço', type: 6},
        {id: 18, eventTime: 65128523, owner: 'Gonçalo Condeço', type: 8},
        {id: 19, eventTime: 96321584, owner: 'Gonçalo Condeço', type: 9},
        {id: 24, eventTime: 7539814, owner: 'Gonçalo Condeço', type: 15},
        {id: 29, eventTime: 2064512, owner: 'Gonçalo Condeço', type: 19},
        {id: 31, eventTime: 1241564, owner: 'Gonçalo Condeço', type: 21},
        {id: 34, eventTime: 654123, owner: 'Gonçalo Condeço', type: 24},
        {id: 37, eventTime: 9825134, owner: 'Gonçalo Condeço', type: 28},
        {id: 39, eventTime: 41531615, owner: 'Gonçalo Condeço', type: 29}
    ])

    return (
        <div className='notifs-wrapper'>
            {notifs.map((n) => (
                <p>{n.type + ' ' + n.eventTime}</p>
            ))}
        </div>
    );
}

export default connect(stateToProps, dispatchToProps)(withRouter(Notifications));
  