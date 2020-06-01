import {
    GoogleMap,
    Marker,
    withGoogleMap,
    WithGoogleMapProps,
    withScriptjs,
    WithScriptjsProps,
    DirectionsRenderer, InfoWindow
} from "react-google-maps";
import React, {FC, useEffect, useState} from "react";
import TextField from "@material-ui/core/TextField";
import {Form} from "react-bootstrap";
import {Point} from "../http/httpTypes";

interface IProps extends WithScriptjsProps, WithGoogleMapProps {
    markers: Point[]
    onClick: any
    markerHandler: any

}

const Map : FC<IProps> = (props) => {
    const [edit,setEdit] = useState<boolean>(false)
    const [open,setOpen] = useState<any>({i:null, open:false})
    const [directions,setDirections] = useState<any>()
    const [points, setPoints] = useState<Point[]>([])
    const directionsService = new google.maps.DirectionsService();
    const [ways,setWays] = useState<google.maps.DirectionsWaypoint[]>([]);
    useEffect(()=>{

        directionsService.route(
            {
                origin: points.length < 2 ? undefined : points[0].point,
                destination: points.length < 2 ? undefined : points[points.length-1].point,
                travelMode: google.maps.TravelMode.WALKING,
                waypoints: ways

            },
            (result, status) => {
                if (status === google.maps.DirectionsStatus.OK) {
                    setDirections(result);
                } else {
                    console.error(`error fetching directions ${result}`);
                }
            }
        );

    },[ways])

    useEffect(()=>{
        let intPoints : google.maps.DirectionsWaypoint[] = [];
        for( let i=1; i< points.length;i++){
            intPoints.push({location:points[i].point, stopover:true})
        };
        setWays(intPoints);
    },[points])

    useEffect(() => {
        setPoints(props.markers)
    }, [props.markers])

    const clicked=(index:number)=>{
            setOpen({i:index, open:true})
        console.log("click")

    }

    const addInfo=()=>{
        console.log(edit)

    }

    const handleDesc= (event: any) => {

    }


    return (
        <GoogleMap onClick={props.onClick}
            defaultZoom={8} defaultCenter={{lat: 38.736946, lng: -9.142685}}
            defaultOptions={{mapTypeId: google.maps.MapTypeId.TERRAIN}}>
            {points.map((p:Point, index) => (

                    <Marker label={{text: `${index}`, color: 'white'}}
                            onRightClick={() => props.markerHandler(index)} position={p.point}
                            onClick={() => clicked(index)} onDblClick={addInfo}>
                        {open.open && open.i === index ?
                        <InfoWindow onCloseClick={() => setOpen({i:index, open:false})}>
                            <div>
                                <TextField  disabled={edit} placeholder="Título" value={p.title}/><p/>
                                <Form.Group>
                                    <Form.Control as="textarea" rows={4} maxLength={500} style={{resize: 'none'}}
                                                  placeholder='Escreva algo sobre este local'
                                                  value={p.text}
                                               //   onChange={(event: any) => handleDesc(event)}
                                                  />
                                </Form.Group>
                                <span  style={{"fontSize": "small", "color":"grey"}}>lat: {p.point.lat} <br/> lon: {p.point.lng}</span>
                            </div>
                        </InfoWindow>
                            :null}
                    </Marker>
            ))}
            <DirectionsRenderer
                defaultOptions={{suppressMarkers:true}}
                directions={directions}
            />
        </GoogleMap>
    )
}

export default withScriptjs(withGoogleMap(Map))
