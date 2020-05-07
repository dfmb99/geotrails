import React, {FC, useEffect, useState} from 'react';

import GoogleMapReact, {ClickEventValue} from 'google-map-react';
import {IdiomProps, idiomToProps} from "../../../src/store/appStore";
import {connect} from "react-redux";
import GeneralServices from "../../../src/services/GeneralServices.json";
import Marker from "../Marker/Marker";

interface IProps extends IdiomProps {

}

interface Point {
    lat : number
    lng : number
}
const MapPage : FC<IProps> = (props)=> {

    const[points, setPoints] = useState<Point[]>([])
    const handleClick = (event:ClickEventValue) =>{
        setPoints([...points, {lat:event.lat,lng:event.lng}])
    }


  return (

        <div style={{ height: '100vh', width: '100%' }}>
            <GoogleMapReact
                bootstrapURLKeys={{ key: GeneralServices.apiKeys.mapsJs}}
                defaultCenter={{lat:38.767130, lng:-9.101929}}
                defaultZoom={7.5}
                onClick={(event:ClickEventValue) => handleClick(event)}
            >
                {points.map((p)=>(
                    <Marker lat = {p.lat} lng = {p.lng}/>
                ))}


            </GoogleMapReact>

        </div>
    );
}

export default connect(idiomToProps)(MapPage);
