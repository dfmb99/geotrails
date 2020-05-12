import {GoogleMap, Marker, withGoogleMap, WithGoogleMapProps, withScriptjs, WithScriptjsProps} from "react-google-maps";
import React, {FC, useEffect, useState} from "react";
import {LatLng} from './../http/httpTypes'

interface IProps extends WithScriptjsProps, WithGoogleMapProps {
    markers: LatLng[]
    onClick: any
    markerHandler: any
}

const Map : FC<IProps> = (props) => {

    const [points, setPoints] = useState<LatLng[]>([])

    useEffect(() => {
        setPoints(props.markers)
    }, [props.markers])

    return (
        <GoogleMap onClick={props.onClick}
            defaultZoom={8} defaultCenter={{lat: 38.736946, lng: -9.142685}}>
            {points.map((p, index) => (
                <Marker onRightClick={() => props.markerHandler(index)} position={{lat: p.lat, lng: p.lng}}/>
            ))}
        </GoogleMap>
    )
}

export default withScriptjs(withGoogleMap(Map))