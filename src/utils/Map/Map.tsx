import {
    GoogleMap,
    Marker,
    withGoogleMap,
    WithGoogleMapProps,
    withScriptjs,
    WithScriptjsProps,
    DirectionsRenderer, InfoWindow
} from "react-google-maps";
import React, {FC, useEffect, useRef, useState} from "react";
import "./Map.css"
import {Form} from "react-bootstrap";
import {GeoPoint, Point} from "../../http/httpTypes";
import {connect} from "react-redux";
import {feedbackToProps, IdiomFeedbackProps, idiomToProps, StateProps, stateToProps} from "../../store/appStore";
import {Button} from "@material-ui/core";
import {RouteComponentProps} from "react-router";
import GeneralServices from "../../services/GeneralServices.json";
import {getClosebyGeopoint} from "../../http/http";

import warning from "../../assets/warning.svg";
import markerImg from "../../assets/markerImg.png";
import construcao from "../../assets/construcao.svg";
import dinossauro from "../../assets/dinossauro.svg";
import fossil from "../../assets/fossil.svg";
import mineral from "../../assets/mineral.svg";
import rocha from "../../assets/rocha.svg";



interface IProps extends WithScriptjsProps, WithGoogleMapProps {
    markers: Point[]
    geopoint?:GeoPoint
    onClick: any
    markerHandler: any
    dangerMarkerHandler: any
    callback: any
    dangerMarkers: Point[]
    dangerCallback: any
    editPath:boolean
    pointCallback?:any
    center?:google.maps.LatLng
    currentLoc?:google.maps.LatLng
}


interface IProps extends IdiomFeedbackProps, StateProps, RouteComponentProps<any> {
}


const Map : FC<IProps> = (props) => {

    const TITLE = "TITLE_GROUP"
    const DESCRIPTION = "DESCRIPTION_GROUP"

    const TYPE_CONSTRUCTION = "CONSTRUCTION"
    const TYPE_ROCK = "ROCK"
    const TYPE_MINERAL = "MINERAL"
    const TYPE_FOSSIL = "FOSSIL"
    const TYPE_DINOSAUR = "DINOSAUR"

    let map:any = useRef()

    const [edit,setEdit] = useState<boolean>(false)
    const [editDanger,setEditDanger] = useState<boolean>(false)
    const [open,setOpen] = useState<any>({i:null, open:false})
    const [openDanger,setOpenDanger ] =useState<any>({i:null, open:false})
    const [directions,setDirections] = useState<any>()
    const [points, setPoints] = useState<Point[]>(props.markers !== undefined ? props.markers : [] )
    const directionsService = new google.maps.DirectionsService();
    const [ways,setWays] = useState<google.maps.DirectionsWaypoint[]>([]);
    const [dangerPoints, setDangerPoints] = useState<Point[]>(props.dangerMarkers);
    const [distance, setDistance] = useState<number>(0)

    const [geopoint,setGeopoint] = useState<GeoPoint>({id: -1, title: "", photos: [], point: new google.maps.LatLng({lat: 38.736946, lng: -9.142685}) , text: '', type:''});
    const [openGeoInfo, setOpenGeoInfo] = useState<boolean>(false)

    const [closeby, setCloseby] =useState<GeoPoint[]>([])
    const [openCloseby,setOpenCloseby] = useState<any>({i:null, open:false})

    const [center, setCenter] = useState<google.maps.LatLng> (new google.maps.LatLng({lat: 38.736946, lng: -9.142685}))

    const [current, setCurrent] = useState<google.maps.LatLng| undefined>(undefined)

    useEffect(()=>{
        directionsService.route(
            {
                origin: points.length < 2 ? undefined : points[0].point,
                destination: points.length < 2 ? undefined : points[points.length-1].point,
                travelMode: google.maps.TravelMode.WALKING,
                waypoints: ways,
            },
            (result, status) => {
                if (status === google.maps.DirectionsStatus.OK) {
                    setDirections(result);
                    let dist = result.routes[0].legs
                    let distSum = 0;
                    for(let i = 0; i< dist.length; i++)
                        distSum += dist[i].distance.value

                    props.callback(points, distSum)
                }
                else {
                    console.error("Error fetching directions")
                    console.error(result);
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


    useEffect( ()=>{
        if(props.geopoint !== undefined ) {
            setGeopoint(props.geopoint)
        }
    },[props.geopoint])


    useEffect( ()=>{
        if(props.center !== undefined)
            setCenter(props.center)
    },[props.center])


    useEffect( ()=>{
        if(props.currentLoc !== undefined)
            setCurrent(props.currentLoc)
    },[props.currentLoc])



    useEffect( ()=>{
            typeMarker(geopoint.type)
    },[geopoint.type])



    useEffect(() => {
        if(props.markers !== undefined)
        setPoints(props.markers)
    }, [props.markers])


    useEffect(()=>{
        setDangerPoints(props.dangerMarkers)
    },[props.dangerMarkers])



    const clicked=(index:number)=>{
        setOpen({i:index, open:true})
    }

    const dangerClicked=(index:number)=>{
        setOpenDanger({i:index, openDanger:true})
    }

    const addInfo=()=>{
        setEdit(true)
    }

    const addInfoDanger=()=>{
        setEditDanger(true)
    }

    const handleDesc = (event: any, i:number) => {
        const input = event.currentTarget
        const value = input.value
        const id = input.id
        let titleInput = points[i].title
        let textInput = points[i].text
        let pt = points[i].point

        switch (id) {
            case TITLE:
                titleInput = value as string
                break;
            case DESCRIPTION:
                textInput = value as string
                break;
        }

        let p = [...points]
        p[i].text = textInput
        p[i].title = titleInput
        p[i].point = pt

        setPoints(p)
    }
    const handleDangerDesc = (event: any, i:number) => {
        const input = event.currentTarget
        const value = input.value
        const id = input.id
        let titleInput = dangerPoints[i].title
        let textInput = dangerPoints[i].text
        let pt = dangerPoints[i].point

        switch (id) {
            case TITLE:
                titleInput = value as string
                break;
            case DESCRIPTION:
                textInput = value as string
                break;
        }

        let p = [...dangerPoints]
        p[i].text = textInput
        p[i].title = titleInput
        p[i].point = pt

        setDangerPoints(p)
    }
    const removeMarker =(i:number)=>{
        let p = [...points]
        p.splice(i,1);
        setPoints(p)
        props.markerHandler(i)
    }

    const submit = () =>{
        props.callback(points, distance)
        props.dangerCallback(dangerPoints)
        setEdit(false)
        setEditDanger(false)
    }

    const typeMarker = (t:string) => {
        switch(t){
            case TYPE_CONSTRUCTION:
                  return construcao
                break;
            case TYPE_ROCK:
                return rocha
                break;
            case TYPE_MINERAL:
                return mineral
                break;
            case TYPE_FOSSIL:
                return fossil
                break;
            case TYPE_DINOSAUR:
                return dinossauro
                break;
        }
    }

    const openGeo = () =>{
        if(geopoint.id !== 0)
            setOpenGeoInfo(!openGeoInfo)
    }

    const goto=(id:number)=>{
        props.history.push(GeneralServices.paths.geopoint + '/' + id)
    }

    const getCloseby = () => {
        if (geopoint.id === -1 || geopoint.id === 0) {
            let sw = map.getBounds().getSouthWest()
            let ne = map.getBounds().getNorthEast()
            getClosebyGeopoint(props.token, sw.lat(), sw.lng(), ne.lat(), ne.lng(), props.idiom.idiom).then(
                response => {
                    setCloseby(response.data)
                }
            )
        }
    }


    return (
        <GoogleMap onClick={props.onClick} ref={el => map = el}  defaultZoom={ 8 }
                   center={center}
                   defaultOptions={{mapTypeId: google.maps.MapTypeId.TERRAIN}} onIdle={getCloseby} >
            {props.markers !== undefined ?
                <>
            {points.map((p:Point, index) => (
                <Marker label={{text: `${index}`, color: 'white'}}
                        onRightClick={() => removeMarker(index)} position={p.point}
                        onClick={() => clicked(index)} icon = {markerImg}>
                    {open.open && open.i === index ?
                        <InfoWindow onCloseClick={() => setOpen({i:index, open:false})}>
                            <div className='info-wrapper'>
                                { !edit ?
                                    <>
                                        <span className='info-title-wrapper'>{p.title}</span>
                                        <span className='text-wrapper' >{p.text}</span>
                                        <div className='button-wrapper' >
                                            {props.editPath ?
                                                <>
                                                     <Button className='button' onClick={addInfo}>{props.idiom.map.edit}</Button><br/>
                                                </>
                                            :null}
                                            </div>
                                    </>
                                    :
                                    <>
                                        <Form.Group controlId={TITLE}>
                                            <Form.Control size="sm" className='input-title-wrapper'
                                                          placeholder= {props.idiom.map.infoLocal}
                                                          value={p.title !== '' ? p.title : undefined}
                                                          onChange={(event: any) => handleDesc(event, index)}/>
                                        </Form.Group>
                                        <Form.Group controlId={DESCRIPTION}>
                                            <Form.Control size="sm" className='input-text-wrapper' as="textarea" maxLength={500}
                                                          placeholder= {props.idiom.map.infoDesc}
                                                          value={p.text !== '' ? p.text : undefined}
                                                          onChange={(event: any) => handleDesc(event, index)}
                                            />
                                        </Form.Group>
                                        <div className='button-wrapper' >
                                            <Button className='button' onClick={submit}>{props.idiom.map.edit}</Button><br/>
                                        </div>
                                    </>
                                }
                                <span className='info-footer' >lat: {p.point.lat} <br/> lon: {p.point.lng}</span>
                            </div>
                        </InfoWindow>
                        :null}
                </Marker>
            ))}
            {dangerPoints.map((p:Point, index) => (
                <Marker onRightClick={() => props.dangerMarkerHandler(index)} position={p.point}
                        onClick={() => dangerClicked(index)} icon={warning}>
            {openDanger.openDanger && openDanger.i === index ?
                <InfoWindow onCloseClick={() => setOpenDanger({i:index, open:false})}>
                <div className='info-wrapper'>
                { !editDanger ?
                    <>
                        <span className='info-title-wrapper'>{p.title}</span>
                        <span className='text-wrapper' >{p.text}</span>
                        <div className='button-wrapper' >
                            {props.editPath ?
                                <>
                                    <Button className='button' onClick={addInfoDanger}> {props.idiom.map.edit}</Button><br/>
                                </>
                            : null}
                        </div>
                    </>
                    :
                    <>
                        <Form.Group controlId={TITLE}>
                            <Form.Control size="sm" className='input-title-wrapper'
                                          placeholder=  {props.idiom.map.infoLocalDanger}
                                          value={p.title !== '' ? p.title : undefined}
                                          onChange={(event: any) => handleDangerDesc(event, index)}/>
                        </Form.Group>
                        <Form.Group controlId={DESCRIPTION}>
                            <Form.Control size="sm" className='input-text-wrapper' as="textarea" maxLength={500}
                                          placeholder= {props.idiom.map.infoDescDanger}
                                          value={p.text !== '' ? p.text : undefined}
                                          onChange={(event: any) => handleDangerDesc(event, index)}
                            />
                        </Form.Group>
                        <div className='button-wrapper' >
                            <Button className='button' onClick={submit}>{props.idiom.map.save}</Button><br/>
                        </div>
                    </>
                }
                <span className='info-footer' >lat: {p.point.lat} <br/> lon: {p.point.lng}</span>
                </div>
                </InfoWindow>
                :null}
                </Marker>

            ))}
            {points.length > 1 &&
            <DirectionsRenderer
                defaultOptions={{suppressMarkers: true, preserveViewport: props.editPath}}
                directions={directions}
            />

            }
            </>
            : null}
            {geopoint.id !== -1 ?
                <Marker position={geopoint.point} onClick={openGeo} icon={typeMarker(geopoint.type)}>
                    {openGeoInfo ?
                        <InfoWindow onCloseClick={() => setOpenGeoInfo(false)} >
                            <>
                            <Button onClick={()=>goto(geopoint.id)}>{geopoint.title}</Button>
                            </>
                        </InfoWindow>
                    :null}
                </Marker>
            :null}

            {(geopoint.id ===-1 || geopoint.id ===0) && closeby !== undefined && closeby.length>0 ?
                <>
                {closeby.map((g:GeoPoint, i:number) =>(

                        <Marker position={g.point} onClick={() => setOpenCloseby({i:i, open:true})} icon={typeMarker(g.type)}>
                            { openCloseby.open && openCloseby.i === i && g.point !== undefined ?

                                <InfoWindow onCloseClick={() => setOpenCloseby({i:i, open:false})} >
                                    <>
                                        <div className='info-wrapper'>
                                            <span className='info-title-wrapper'>{g.title}</span><br/>
                                            <Button className='closeby-button' onClick={()=>goto(g.id)}>Ver Mais</Button><p/>
                                            <span className='info-footer' >lat: {g.point.lat} <br/> lon: {g.point.lng}</span>
                                        </div>
                                    </>
                                </InfoWindow>

                                :null}
                        </Marker>
                    ))}
                </>
                :null}

            {current !== undefined ?
                <Marker position={current} icon={markerImg} defaultAnimation={google.maps.Animation.BOUNCE}/>
            :
                    null}
            }


        </GoogleMap>
    )
}

export default connect(idiomToProps, feedbackToProps)(withScriptjs(withGoogleMap(Map)))
